#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Génère sql/seed.sql : 2 ans d'historique réaliste pour la base car_rental.

Utilisation (Python 3.8+, aucune bibliothèque à installer) :
    python sql/generate_seed.py                 # histoire qui se termine aujourd'hui
    python sql/generate_seed.py --today 2026-11-22
    python sql/generate_seed.py --base 1.9      # plus ou moins de demande

Le générateur est DÉTERMINISTE : même date + même graine = même fichier.

Ce que contient l'historique et les MOTIFS VOLONTAIRES (à expliquer dans le rapport) :
  1. Saisonnalité        : pic en juillet-août, bosse en décembre, creux en hiver, creux pendant le
                           Ramadan, pics autour de l'Aïd et du Nouvel An.
  2. Week-ends           : les locations démarrent surtout le vendredi et le samedi.
  3. Profils de clients  : JEUNE, FAMILLE, PRO, TOURISTE (catégories, durées, jours et saisons différents).
  4. Retards             : la probabilité de retard dépend de l'âge du conducteur, de l'ancienneté du
                           permis et de la durée (voir proba_retard).
  5. Annulations         : plus fréquentes quand la réservation est faite longtemps à l'avance et chez
                           les jeunes.
  6. Anomalies           : ~1 % des locations ont un kilométrage anormalement élevé.

FORMULE DE FACTURE (identique à celle du métier, Option B) :
    jours        = max(1, date_fin - date_debut)
    montant_ht   = jours * tarif_journalier + somme(prix_applique * jours)
    jours_retard = max(0, jour du retour réel - date_retour_prevue)
    penalites    = jours_retard * TAUX_PENALITE_RETARD * tarif_journalier
    tva          = TAUX_TVA * (montant_ht + penalites)
    total        = montant_ht + penalites + tva          (tout arrondi à 2 décimales)

Contraintes respectées (vérifiées par sql/verif-seed.sql) :
  - aucun chevauchement de périodes sur un même véhicule (réservations non annulées, retards compris,
    et opérations de maintenance), les deux jours extrêmes étant inclus ;
  - statut du véhicule cohérent avec les locations ouvertes ; statut des réservations cohérent ;
  - âge >= 18 ans et permis obtenu avant chaque location.
"""
import argparse
import uuid
import math
import random
import sys
from datetime import date, datetime, timedelta
from decimal import Decimal, ROUND_HALF_UP
from pathlib import Path

GRAINE = 2026
TAUX_TVA = Decimal("0.20")
TAUX_PENALITE_RETARD = Decimal("0.10")
BASE_DEFAUT = 1.9            # demande moyenne de base (réglé pour ~1 400 locations sur 2 ans)
NB_CLIENTS = 280
DUREE_HISTORIQUE_JOURS = 730
HORIZON_FUTUR_JOURS = 75

# Hash BCrypt des comptes de démonstration (sql/comptes-demo.sql) : tous les comptes générés
# utilisent le même mot de passe que le compte de démo de leur rôle.
HASH_ADMIN = "$2a$10$EbX1tgZswAWtK9jIcr1wLOCG0n2Al9HAYvbe7/aJUU0dzWODQnswq"      # Admin123!
HASH_AGENT = "$2a$10$snNBAAl9Z/2csnbMsXdhvOiOVQ/1/npHGbO3Vmwb9Y32aLXcSltw."      # Agent123!
HASH_CLIENT = "$2a$10$sNF9Y.sSpzt7kd2zxegzre.rYoNEp7CuHSPS3ZM9eWPBmdO7xwA7a"     # Client123!

CATEGORIES = ["Citadine", "Économique", "Berline", "SUV", "Utilitaire", "Luxe"]

# (catégorie, marque, modèle, carburant, boîte, places, tarif/jour en MAD)

def photo_vehicule(id_vehicule):
    """Nom (UUID fixe) de la photo du véhicule, fournie dans sql/photos/ et copiée par deploy.bat."""
    return str(uuid.uuid5(uuid.NAMESPACE_URL, "car-rental-jee/vehicule/%d" % id_vehicule)) + ".jpg"


VEHICULES = [
    ("Citadine", "Hyundai", "i10", "ESSENCE", "MANUELLE", 5, 250),
    ("Citadine", "Kia", "Picanto", "ESSENCE", "MANUELLE", 5, 260),
    ("Citadine", "Renault", "Clio", "DIESEL", "MANUELLE", 5, 300),
    ("Citadine", "Peugeot", "208", "ESSENCE", "MANUELLE", 5, 320),
    ("Citadine", "Toyota", "Yaris", "HYBRIDE", "AUTOMATIQUE", 5, 350),
    ("Citadine", "Fiat", "500", "ESSENCE", "MANUELLE", 4, 330),
    ("Citadine", "Dacia", "Spring", "ELECTRIQUE", "AUTOMATIQUE", 4, 300),
    ("Économique", "Dacia", "Logan", "DIESEL", "MANUELLE", 5, 260),
    ("Économique", "Dacia", "Logan", "ESSENCE", "MANUELLE", 5, 270),
    ("Économique", "Dacia", "Sandero", "DIESEL", "MANUELLE", 5, 270),
    ("Économique", "Dacia", "Sandero Stepway", "ESSENCE", "MANUELLE", 5, 300),
    ("Économique", "Suzuki", "Swift", "ESSENCE", "MANUELLE", 5, 290),
    ("Économique", "Citroën", "C3", "DIESEL", "MANUELLE", 5, 290),
    ("Berline", "Peugeot", "308", "DIESEL", "MANUELLE", 5, 480),
    ("Berline", "Renault", "Mégane", "DIESEL", "AUTOMATIQUE", 5, 520),
    ("Berline", "Volkswagen", "Golf", "DIESEL", "AUTOMATIQUE", 5, 560),
    ("Berline", "Skoda", "Octavia", "DIESEL", "AUTOMATIQUE", 5, 600),
    ("Berline", "Toyota", "Corolla", "HYBRIDE", "AUTOMATIQUE", 5, 620),
    ("Berline", "Volkswagen", "Passat", "DIESEL", "AUTOMATIQUE", 5, 700),
    ("SUV", "Dacia", "Duster", "DIESEL", "MANUELLE", 5, 450),
    ("SUV", "Dacia", "Duster", "ESSENCE", "MANUELLE", 5, 430),
    ("SUV", "Renault", "Captur", "DIESEL", "AUTOMATIQUE", 5, 480),
    ("SUV", "Peugeot", "3008", "DIESEL", "AUTOMATIQUE", 5, 650),
    ("SUV", "Hyundai", "Tucson", "DIESEL", "AUTOMATIQUE", 5, 720),
    ("SUV", "Kia", "Sportage", "DIESEL", "AUTOMATIQUE", 5, 740),
    ("SUV", "Toyota", "RAV4", "HYBRIDE", "AUTOMATIQUE", 5, 820),
    ("SUV", "Peugeot", "5008", "DIESEL", "AUTOMATIQUE", 7, 700),
    ("SUV", "Nissan", "Qashqai", "ESSENCE", "AUTOMATIQUE", 5, 680),
    ("Utilitaire", "Dacia", "Dokker", "DIESEL", "MANUELLE", 5, 350),
    ("Utilitaire", "Renault", "Kangoo", "DIESEL", "MANUELLE", 3, 380),
    ("Utilitaire", "Peugeot", "Partner", "DIESEL", "MANUELLE", 3, 380),
    ("Utilitaire", "Citroën", "Berlingo", "DIESEL", "MANUELLE", 3, 400),
    ("Luxe", "Mercedes", "Classe C", "DIESEL", "AUTOMATIQUE", 5, 1100),
    ("Luxe", "BMW", "Série 3", "DIESEL", "AUTOMATIQUE", 5, 1200),
    ("Luxe", "Audi", "A4", "DIESEL", "AUTOMATIQUE", 5, 1150),
    ("Luxe", "Mercedes", "Classe E", "DIESEL", "AUTOMATIQUE", 5, 1400),
]

# (libellé, prix par jour en MAD)
EQUIPEMENTS = [
    ("GPS", 40),
    ("Siège enfant", 30),
    ("Conducteur supplémentaire", 50),
    ("Siège rehausseur", 25),
    ("Wi-Fi 4G", 35),
]

# Demande globale : facteur par mois (index 1 = janvier) et par jour de départ (0 = lundi)
FACTEUR_MOIS = [None, 0.80, 0.75, 0.85, 1.00, 1.05, 1.30, 1.85, 2.00, 1.10, 0.90, 0.80, 1.15]
FACTEUR_JOUR = [0.85, 0.80, 0.85, 1.00, 1.45, 1.50, 1.00]

# Événements : (début, fin, facteur)
EVENEMENTS = [
    (date(2024, 12, 26), date(2025, 1, 2), 1.3),    # Nouvel An
    (date(2025, 3, 1), date(2025, 3, 29), 0.7),     # Ramadan 2025
    (date(2025, 3, 27), date(2025, 4, 2), 1.4),     # Aïd el-Fitr 2025
    (date(2025, 6, 3), date(2025, 6, 9), 1.6),      # Aïd el-Adha 2025
    (date(2025, 12, 26), date(2026, 1, 2), 1.3),    # Nouvel An
    (date(2026, 2, 18), date(2026, 3, 19), 0.7),    # Ramadan 2026
    (date(2026, 3, 17), date(2026, 3, 23), 1.4),    # Aïd el-Fitr 2026
    (date(2026, 5, 24), date(2026, 5, 30), 1.6),    # Aïd el-Adha 2026
    (date(2026, 12, 26), date(2027, 1, 2), 1.3),    # Nouvel An
]

# Profils de clients
SEGMENTS = {
    "JEUNE": dict(
        part=0.26, age=(19, 25), activite=(0.0, 0.6), lead=(0, 10), km_jour=(80, 170),
        cat={"Citadine": .45, "Économique": .40, "Berline": .08, "SUV": .05, "Utilitaire": .0, "Luxe": .02},
        duree=[(1, .15), (2, .30), (3, .28), (4, .14), (5, .08), (7, .05)],
        mois=[None, .8, .8, .9, 1.0, 1.0, 1.2, 1.5, 1.5, 1.0, .9, .8, 1.3],
        jour=[.6, .6, .7, 1.0, 1.6, 1.8, 1.3],
        equip={"GPS": .15, "Conducteur supplémentaire": .05, "Wi-Fi 4G": .10},
    ),
    "FAMILLE": dict(
        part=0.27, age=(30, 52), activite=(0.0, 0.5), lead=(7, 45), km_jour=(90, 200),
        cat={"Citadine": .08, "Économique": .12, "Berline": .22, "SUV": .48, "Utilitaire": .02, "Luxe": .08},
        duree=[(3, .10), (4, .15), (5, .18), (6, .15), (7, .20), (10, .12), (14, .10)],
        mois=[None, .7, .7, .8, 1.0, 1.0, 1.3, 2.0, 2.0, 1.1, .8, .7, 1.5],
        jour=[.6, .6, .7, 1.0, 1.7, 1.7, 1.0],
        equip={"GPS": .25, "Siège enfant": .55, "Siège rehausseur": .25, "Conducteur supplémentaire": .15},
    ),
    "PRO": dict(
        part=0.25, age=(27, 58), activite=(0.7, 0.5), lead=(0, 5), km_jour=(110, 240),
        cat={"Citadine": .10, "Économique": .15, "Berline": .40, "SUV": .10, "Utilitaire": .22, "Luxe": .03},
        duree=[(1, .35), (2, .30), (3, .18), (4, .10), (5, .07)],
        mois=[None, 1.1, 1.1, 1.1, 1.1, 1.1, 1.0, .8, .5, 1.2, 1.2, 1.1, .9],
        jour=[1.6, 1.5, 1.4, 1.1, .7, .3, .4],
        equip={"GPS": .25, "Wi-Fi 4G": .15},
    ),
    "TOURISTE": dict(
        part=0.22, age=(28, 66), activite=(0.0, 0.4), lead=(20, 90), km_jour=(130, 300),
        cat={"Citadine": .05, "Économique": .07, "Berline": .20, "SUV": .40, "Utilitaire": .0, "Luxe": .28},
        duree=[(3, .10), (5, .10), (7, .25), (10, .25), (14, .20), (21, .10)],
        mois=[None, .5, .5, .7, 1.0, 1.1, 1.5, 2.6, 2.6, 1.2, .8, .6, 1.5],
        jour=[.9, .8, .8, 1.0, 1.4, 1.5, 1.2],
        equip={"GPS": .60, "Conducteur supplémentaire": .35, "Wi-Fi 4G": .30, "Siège enfant": .10},
    ),
}

# Saisonnalité par catégorie (facteur appliqué à la préférence du profil, par numéro de mois)
SAISON_CATEGORIE = {
    "SUV": {6: 1.4, 7: 1.8, 8: 1.8, 12: 1.2},
    "Luxe": {7: 1.6, 8: 1.7, 12: 1.6},
    "Utilitaire": {7: 0.7, 8: 0.4},
}

PRENOMS = ["Youssef", "Mohamed", "Ahmed", "Omar", "Hamza", "Ayoub", "Mehdi", "Amine", "Anas", "Karim",
           "Rachid", "Said", "Hicham", "Reda", "Bilal", "Zakaria", "Yassine", "Adil", "Walid", "Soufiane",
           "Fatima", "Khadija", "Aicha", "Salma", "Imane", "Sara", "Meryem", "Hajar", "Nadia", "Zineb",
           "Laila", "Houda", "Kenza", "Rania", "Ghita", "Asmae", "Siham", "Loubna", "Samira", "Yasmine"]
NOMS = ["Alaoui", "Benani", "El Idrissi", "Bennis", "Tazi", "Fassi", "Berrada", "Lahlou", "Chraibi", "Saidi",
        "Amrani", "Naciri", "Kettani", "Benjelloun", "Ouazzani", "Sebti", "Lamrani", "Mansouri", "Zniber",
        "Bouzid", "Haddad", "El Amrani", "Cherkaoui", "Skalli", "Benkirane", "El Fassi", "Rhazi", "Daoudi",
        "Belkadi", "Ziani", "Ait Ali", "Bakkali", "Hajji", "Mernissi", "Tahiri", "El Mansouri"]
LETTRES_PLAQUE = "ABDEHJKTW"

TYPES_MAINTENANCE = [
    # (type, probabilité, jours d'immobilisation, coût min, coût max)
    ("Vidange", .46, 1, 400, 900),
    ("Contrôle des freins", .16, 1, 800, 2500),
    ("Révision complète", .14, 2, 1200, 3000),
    ("Changement de pneus", .12, 1, 2000, 5000),
    ("Contrôle technique", .07, 1, 200, 300),
    ("Batterie", .05, 1, 700, 1500),
]


def arrondi(x):
    return Decimal(x).quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--today", help="date de fin de l'historique (AAAA-MM-JJ), par défaut aujourd'hui")
    ap.add_argument("--base", type=float, default=BASE_DEFAUT, help="demande moyenne de base")
    ap.add_argument("--out", default=str(Path(__file__).with_name("seed.sql")), help="fichier de sortie")
    args = ap.parse_args()

    aujourdhui = date.fromisoformat(args.today) if args.today else date.today()
    debut = aujourdhui - timedelta(days=DUREE_HISTORIQUE_JOURS)
    rng = random.Random(GRAINE)

    def choix_pondere(options):
        """options : liste de (valeur, poids)."""
        total = sum(p for _, p in options)
        r = rng.random() * total
        cumul = 0.0
        for v, p in options:
            cumul += p
            if r <= cumul:
                return v
        return options[-1][0]

    def poisson(lam):
        seuil, k, p = math.exp(-lam), 0, 1.0
        while True:
            p *= rng.random()
            if p <= seuil:
                return k
            k += 1

    def facteur_demande(d):
        f = FACTEUR_MOIS[d.month] * FACTEUR_JOUR[d.weekday()]
        for a, b, m in EVENEMENTS:
            if a <= d <= b:
                f *= m
        return f

    # ------------------------------------------------------------------ véhicules
    vehicules = []
    plaques = set()
    for i, (cat, marque, modele, carb, boite, places, tarif) in enumerate(VEHICULES, start=1):
        while True:
            plaque = "%05d-%s-%d" % (rng.randint(10000, 99999), rng.choice(LETTRES_PLAQUE), rng.randint(1, 89))
            if plaque not in plaques:
                plaques.add(plaque)
                break
        vehicules.append(dict(id=i, cat=cat, marque=marque, modele=modele, plaque=plaque, carb=carb,
                              boite=boite, places=places, tarif=Decimal(tarif),
                              km0=rng.randint(5000, 70000), occ=[], events=[], statut="DISPONIBLE"))
    par_cat = {c: [v for v in vehicules if v["cat"] == c] for c in CATEGORIES}

    def libre(v, a, b):
        """Le véhicule est-il libre du jour a au jour b inclus ?"""
        return all(b < x or a > y for x, y in v["occ"])

    equip_prix = dict(EQUIPEMENTS)
    equip_id = {lib: i for i, (lib, _) in enumerate(EQUIPEMENTS, start=1)}

    # ------------------------------------------------------------------ clients
    clients = []
    for i in range(NB_CLIENTS):
        seg = choix_pondere([(s, c["part"]) for s, c in SEGMENTS.items()])
        c = SEGMENTS[seg]
        active_depuis = debut + timedelta(days=int((DUREE_HISTORIQUE_JOURS - 45) * rng.random() ** 1.5))
        age = rng.randint(*c["age"])
        naissance = active_depuis - timedelta(days=int(age * 365.25) + rng.randint(0, 364))
        if seg == "JEUNE":
            annees_permis = rng.uniform(0.3, max(0.5, age - 18))
        elif rng.random() < 0.08:
            annees_permis = rng.uniform(0.3, 1.9)               # conducteur adulte à permis récent
        else:
            annees_permis = rng.uniform(2.0, age - 18)
        permis = active_depuis - timedelta(days=int(annees_permis * 365.25))
        prenom, nom = rng.choice(PRENOMS), rng.choice(NOMS)
        clients.append(dict(
            idx=i, seg=seg, active_depuis=active_depuis, naissance=naissance, permis=permis,
            prenom=prenom, nom=nom,
            email="%s.%s%d@exemple.ma" % (prenom.lower(), nom.lower().replace(" ", ""), i + 1),
            tel="06%08d" % rng.randint(0, 99999999),
            poids=math.exp(rng.gauss(*c["activite"])), reservations=[]))

    # Le compte de démo client@car-rental.ma (id 3) est un vrai client : il a un historique à afficher.
    clients.insert(0, dict(idx=-1, demo=True, seg="PRO", active_depuis=debut, naissance=date(1995, 3, 14),
                           permis=date(2014, 6, 2), prenom="Demo", nom="Client", email="client@car-rental.ma",
                           tel=None, poids=3.0, reservations=[]))

    def choisir_client(d):
        candidats = [c for c in clients if c["active_depuis"] <= d]
        if not candidats:
            return None
        poids = []
        for c in candidats:
            s = SEGMENTS[c["seg"]]
            poids.append(c["poids"] * s["mois"][d.month] * s["jour"][d.weekday()])
        return choix_pondere(list(zip(candidats, poids)))

    def proba_retard(client, d, duree):
        """Probabilité qu'une location se termine en retard (le motif que le modèle ML doit retrouver)."""
        age = (d - client["naissance"]).days / 365.25
        permis = (d - client["permis"]).days / 365.25
        p = 0.06
        if age < 25:
            p += 0.20
        elif age < 30:
            p += 0.06
        if permis < 2:
            p += 0.12
        if duree >= 8:
            p += 0.06
        return min(p, 0.60)

    def jours_de_retard():
        return choix_pondere([(1, .55), (2, .25), (3, .12), (4, .04), (5, .02), (7, .02)])

    def equipements_pour(seg):
        return [lib for lib, p in SEGMENTS[seg]["equip"].items() if rng.random() < p]

    reservations = []

    def nouvelle_reservation(client, v, d0, duree, statut, cree, equipements, annulee_le=None):
        r = dict(client=client, veh=v, d0=d0, d1=d0 + timedelta(days=duree), duree=duree, statut=statut,
                 cree=cree, annulee_le=annulee_le, equip=equipements, loc=None)
        reservations.append(r)
        client["reservations"].append(r)
        return r

    def date_creation(client, d0, lead):
        lead = max(0, min(lead, (d0 - client["active_depuis"]).days))
        if lead == 0:
            return datetime(d0.year, d0.month, d0.day, rng.randint(6, 8), rng.randint(0, 59), rng.randint(0, 59))
        j = d0 - timedelta(days=lead)
        return datetime(j.year, j.month, j.day, rng.randint(8, 22), rng.randint(0, 59), rng.randint(0, 59))

    def tirer_lead(seg):
        a, b = SEGMENTS[seg]["lead"]
        return rng.randint(a, b)

    # ------------------------------------------------------------------ 1. situation actuelle de la flotte
    melange = vehicules[:]
    rng.shuffle(melange)
    en_maintenance_now = melange[:2]
    ouverts = melange[2:14]                      # 12 locations en cours : 3 en retard, 9 dans les temps
    for v in en_maintenance_now:
        v["occ"].append((aujourdhui - timedelta(days=2), aujourdhui + timedelta(days=4)))
        v["statut"] = "MAINTENANCE"

    for k, v in enumerate(ouverts):
        en_retard = k < 3
        if en_retard:
            d0 = aujourdhui - timedelta(days=rng.randint(7, 10))
            fin = aujourdhui - timedelta(days=rng.randint(1, 4))
        else:
            d0 = aujourdhui - timedelta(days=rng.randint(0, 5))
            fin = d0 + timedelta(days=rng.randint(2, 8))
            if fin <= aujourdhui:
                fin = aujourdhui + timedelta(days=rng.randint(1, 4))
        duree = (fin - d0).days
        client = None
        for _ in range(200):
            client = choisir_client(d0)
            if client and client["active_depuis"] <= d0 - timedelta(days=1):
                break
        cree = date_creation(client, d0, tirer_lead(client["seg"]))
        r = nouvelle_reservation(client, v, d0, duree, "CONVERTIE", cree, equipements_pour(client["seg"]))
        r["ouverte"] = True
        v["occ"].append((d0, max(fin, aujourdhui) + timedelta(days=7)))
        v["statut"] = "LOUE"

    # ------------------------------------------------------------------ 2. maintenance historique (bloque le véhicule)
    maintenances = []
    for v in vehicules:
        d = debut + timedelta(days=rng.randint(10, 80))
        while d <= aujourdhui - timedelta(days=8):
            typ, _, jours, cmin, cmax = choix_pondere([(t, t[1]) for t in TYPES_MAINTENANCE])
            fin = d + timedelta(days=jours - 1)
            if libre(v, d - timedelta(days=1), fin + timedelta(days=1)):
                v["occ"].append((d, fin))
                m = dict(veh=v, date=fin, type=typ, cout=Decimal(round(rng.uniform(cmin, cmax), -1)))
                maintenances.append(m)
                v["events"].append(("M", d, m))
            d += timedelta(days=rng.randint(65, 115))

    # ------------------------------------------------------------------ 3. historique des locations
    perdues = 0
    d = debut
    while d <= aujourdhui:
        for _ in range(poisson(args.base * facteur_demande(d))):
            client = choisir_client(d)
            if client is None:
                continue
            seg = client["seg"]
            cfg = SEGMENTS[seg]
            duree = choix_pondere(cfg["duree"])
            retard = jours_de_retard() if rng.random() < proba_retard(client, d, duree) else 0
            # tout doit être terminé avant aujourd'hui (les locations en cours sont créées plus haut)
            while duree > 1 and d + timedelta(days=duree + retard) > aujourdhui:
                duree -= 1
            if d + timedelta(days=duree + retard) > aujourdhui:
                continue

            # catégories dans l'ordre de préférence du profil ; on prend le premier véhicule libre
            categories = [c for c in CATEGORIES if cfg["cat"][c] > 0]
            ordre = []
            restantes = [(c, cfg["cat"][c] * SAISON_CATEGORIE.get(c, {}).get(d.month, 1.0)) for c in categories]
            while restantes:
                c = choix_pondere(restantes)
                ordre.append(c)
                restantes = [(x, p) for x, p in restantes if x != c]
            vehicule = None
            for c in ordre:
                libres = [v for v in par_cat[c] if libre(v, d, d + timedelta(days=duree + retard))]
                if libres:
                    vehicule = rng.choice(libres)
                    break
            if vehicule is None:
                perdues += 1
                continue

            lead = tirer_lead(seg)
            cree = date_creation(client, d, lead)
            lead_reel = (d - cree.date()).days
            p_annul = min(0.03 + 0.002 * lead_reel + (0.05 if seg == "JEUNE" else 0.0), 0.20)
            equip = equipements_pour(seg)
            if rng.random() < p_annul:
                jours_avant = rng.randint(1, max(1, lead_reel)) if lead_reel > 0 else 0
                quand = cree + timedelta(days=rng.randint(0, max(0, lead_reel - 1)), hours=rng.randint(1, 20))
                if quand.date() >= d:
                    quand = datetime(d.year, d.month, d.day, 0, 0, 0) - timedelta(hours=rng.randint(1, 20))
                if quand < cree:
                    quand = cree + timedelta(minutes=rng.randint(10, 600))
                nouvelle_reservation(client, vehicule, d, duree, "ANNULEE", cree, equip, annulee_le=quand)
                continue

            r = nouvelle_reservation(client, vehicule, d, duree, "CONVERTIE", cree, equip)
            r["retard"] = retard
            vehicule["occ"].append((d, d + timedelta(days=duree + retard)))
        d += timedelta(days=1)

    # ------------------------------------------------------------------ 4. réservations à venir
    for k in range(1, HORIZON_FUTUR_JOURS + 1):
        d = aujourdhui + timedelta(days=k)
        for _ in range(poisson(args.base * facteur_demande(d) * 0.30)):
            client = choisir_client(d)
            if client is None:
                continue
            seg = client["seg"]
            duree = choix_pondere(SEGMENTS[seg]["duree"])
            categories = [(c, p * SAISON_CATEGORIE.get(c, {}).get(d.month, 1.0))
                          for c, p in SEGMENTS[seg]["cat"].items() if p > 0]
            vehicule = None
            while categories and vehicule is None:
                c = choix_pondere(categories)
                categories = [(x, p) for x, p in categories if x != c]
                libres = [v for v in par_cat[c] if libre(v, d, d + timedelta(days=duree))]
                if libres:
                    vehicule = rng.choice(libres)
            if vehicule is None:
                continue
            lead = max(tirer_lead(seg), k)
            cree = date_creation(client, d, lead)
            if cree.date() > aujourdhui:
                cree = datetime(aujourdhui.year, aujourdhui.month, aujourdhui.day, rng.randint(6, 8), 0, 0)
            if rng.random() < 0.05:
                quand = cree + timedelta(hours=rng.randint(1, 48))
                nouvelle_reservation(client, vehicule, d, duree, "ANNULEE", cree, equipements_pour(seg), annulee_le=quand)
            else:
                nouvelle_reservation(client, vehicule, d, duree, "CONFIRMEE", cree, equipements_pour(seg))
                vehicule["occ"].append((d, d + timedelta(days=duree)))

    # ------------------------------------------------------------------ 5. locations, retours, factures
    agents = [(2, .40), (4, .35), (5, .25)]
    locations, factures = [], []
    for r in reservations:
        if r["statut"] != "CONVERTIE":
            continue
        v, seg = r["veh"], SEGMENTS[r["client"]["seg"]]
        d0, d1 = r["d0"], r["d1"]
        depart = datetime(d0.year, d0.month, d0.day, rng.randint(8, 18), rng.randint(0, 59))
        if r["cree"] >= depart:
            depart = r["cree"] + timedelta(hours=1)
        ouverte = r.get("ouverte", False)
        loc = dict(res=r, agent=choix_pondere(agents), depart=depart, prevue=d1, retour=None,
                   carb_dep=100 if rng.random() < 0.8 else rng.randint(60, 95), carb_ret=None, km_ret=None)
        r["loc"] = loc
        v["events"].append(("L", d0, loc))
        locations.append(loc)
        if ouverte:
            continue
        retard = r["retard"]
        jour_retour = d1 + timedelta(days=retard)
        loc["retour"] = datetime(jour_retour.year, jour_retour.month, jour_retour.day, rng.randint(8, 19), rng.randint(0, 59))
        jours_loues = r["duree"] + retard
        if rng.random() < 0.012:                                    # anomalie : kilométrage aberrant
            loc["km_conduit"] = int(jours_loues * rng.uniform(550, 900))
            loc["anomalie"] = True
        else:
            loc["km_conduit"] = max(15, int(jours_loues * rng.uniform(*seg["km_jour"])))
        utilise = loc["km_conduit"] / 7.0
        if rng.random() < 0.40:
            loc["carb_ret"] = rng.randint(90, 100)
        else:
            loc["carb_ret"] = int(min(100, max(3, loc["carb_dep"] - utilise * rng.uniform(0.8, 1.2))))
        loc["agent_id"] = loc["agent"]

        # facture (formule du métier, Option B)
        jours = max(1, (d1 - d0).days)
        equip_total = sum(Decimal(equip_prix[lib]) * jours for lib in r["equip"])
        ht = arrondi(jours * v["tarif"] + equip_total)
        jours_retard = max(0, (loc["retour"].date() - d1).days)
        penalites = arrondi(jours_retard * TAUX_PENALITE_RETARD * v["tarif"])
        tva = arrondi(TAUX_TVA * (ht + penalites))
        factures.append(dict(loc=loc, ht=ht, tva=tva, pen=penalites, total=ht + penalites + tva,
                             emission=loc["retour"] + timedelta(minutes=rng.randint(2, 20))))

    # ------------------------------------------------------------------ 6. kilométrage : chaîne cohérente par véhicule
    for v in vehicules:
        odo = v["km0"]
        for kind, quand, obj in sorted(v["events"], key=lambda e: e[1]):
            if kind == "M":
                obj["km"] = odo
            else:
                obj["km_dep"] = odo
                if obj["retour"] is not None:
                    obj["km_ret"] = odo + obj["km_conduit"]
                    odo = obj["km_ret"]
        v["km"] = odo

    # ------------------------------------------------------------------ 7. identifiants (ordre chronologique)
    reservations.sort(key=lambda r: (r["cree"], r["client"]["idx"]))
    for i, r in enumerate(reservations, start=1):
        r["id"] = i
    locations.sort(key=lambda l: (l["depart"], l["res"]["id"]))
    for i, l in enumerate(locations, start=1):
        l["id"] = i
    factures.sort(key=lambda f: (f["emission"], f["loc"]["id"]))
    for i, f in enumerate(factures, start=1):
        f["id"] = i
    maintenances.sort(key=lambda m: (m["date"], m["veh"]["id"]))
    for i, m in enumerate(maintenances, start=1):
        m["id"] = i

    # clients : date de création juste avant leur première réservation ; 5 clients inactifs (anciens)
    for c in clients:
        if c.get("demo"):
            c["cree"] = datetime.combine(debut, datetime.min.time())
        elif c["reservations"]:
            premiere = min(r["cree"] for r in c["reservations"])
            c["cree"] = premiere - timedelta(minutes=rng.randint(5, 120))
        else:
            c["cree"] = datetime.combine(c["active_depuis"], datetime.min.time()) + timedelta(hours=rng.randint(8, 20))
        c["actif"] = 1
    anciens = sorted((c for c in clients if c["reservations"] and not c.get("demo")),
                     key=lambda c: max(r["d0"] for r in c["reservations"]))
    for c in anciens[:5]:
        c["actif"] = 0
    clients.sort(key=lambda c: c["cree"])
    suivant = 6
    for c in clients:
        if c.get("demo"):
            c["id"] = 3
        else:
            c["id"] = suivant
            suivant += 1

    # ------------------------------------------------------------------ écriture du SQL
    def q(s):
        return "'" + str(s).replace("\\", "\\\\").replace("'", "''") + "'"

    def dt(x):
        return q(x.strftime("%Y-%m-%d %H:%M:%S"))

    def dd(x):
        return q(x.isoformat())

    def nul(x, f=str):
        return "NULL" if x is None else f(x)

    sortie = []
    w = sortie.append
    w("-- ============================================================================")
    w("-- seed.sql : historique réaliste de l'agence (GÉNÉRÉ par sql/generate_seed.py, ne pas modifier à la main)")
    w("-- Fin de l'historique : %s   |   graine : %d" % (aujourdhui.isoformat(), GRAINE))
    w("--")
    w("-- ATTENTION : ce script REMPLACE toutes les données de la base (catégories, véhicules,")
    w("-- équipements, réservations, locations, factures, maintenance ET utilisateurs).")
    w("-- Il recrée les 3 comptes de démonstration (admin, agent, client) avec les identifiants 1, 2 et 3.")
    w("-- Les tables parametre et entrainement_ml ne sont pas touchées (sauf les 2 taux utilisés pour les factures).")
    w("--")
    w("-- Import : créer la base avec sql/schema.sql (ou car_rental.sql), puis")
    w("--   mysql -u <utilisateur> -p car_rental < sql/seed.sql      (ou onglet Importer de phpMyAdmin)")
    w("-- Tous les comptes générés ont le mot de passe du compte de démo de leur rôle (Agent123! / Client123!).")
    w("-- ============================================================================")
    w("SET NAMES utf8mb4;")
    w("-- Vidage dans l'ordre des dépendances (tables « enfants » d'abord) : fonctionne clés étrangères activées,")
    w("-- sans TRUNCATE (que MySQL/MariaDB refuse sur une table référencée) et sans toucher à FOREIGN_KEY_CHECKS.")
    for t in ["facture", "location", "reservation_equipement", "reservation", "maintenance", "vehicule",
              "equipement", "categorie", "utilisateur"]:
        w("DELETE FROM %s;" % t)
    w("")
    w("INSERT INTO parametre (cle, valeur) VALUES ('TAUX_TVA', '%s'), ('TAUX_PENALITE_RETARD', '%s')" % (TAUX_TVA, TAUX_PENALITE_RETARD))
    w("  ON DUPLICATE KEY UPDATE valeur = VALUES(valeur);")
    w("")
    w("START TRANSACTION;")

    def inserer(table, colonnes, lignes, taille=200):
        for i in range(0, len(lignes), taille):
            w("INSERT INTO %s (%s) VALUES" % (table, ", ".join(colonnes)))
            w(",\n".join(lignes[i:i + taille]) + ";")
        w("")

    # utilisateurs
    cols_u = ["id", "nom", "prenom", "email", "mot_de_passe", "role", "telephone", "date_naissance", "date_permis", "actif", "date_creation"]
    debut_dt = datetime.combine(debut, datetime.min.time())
    lignes = [
        "(1, 'Admin', 'Agence', 'admin@car-rental.ma', %s, 'ADMIN', NULL, NULL, NULL, 1, %s)" % (q(HASH_ADMIN), dt(debut_dt)),
        "(2, 'Agent', 'Comptoir', 'agent@car-rental.ma', %s, 'AGENT', NULL, NULL, NULL, 1, %s)" % (q(HASH_AGENT), dt(debut_dt)),
        "(4, 'Benali', 'Karim', 'karim.benali@car-rental.ma', %s, 'AGENT', '0661000004', NULL, NULL, 1, %s)" % (q(HASH_AGENT), dt(debut_dt)),
        "(5, 'Idrissi', 'Salma', 'salma.idrissi@car-rental.ma', %s, 'AGENT', '0661000005', NULL, NULL, 1, %s)" % (q(HASH_AGENT), dt(debut_dt)),
    ]
    for c in clients:
        lignes.append("(%d, %s, %s, %s, %s, 'CLIENT', %s, %s, %s, %d, %s)" % (
            c["id"], q(c["nom"]), q(c["prenom"]), q(c["email"]), q(HASH_CLIENT), nul(c["tel"], q),
            dd(c["naissance"]), dd(c["permis"]), c["actif"], dt(c["cree"])))
    w("-- Utilisateurs : 1 admin, 2 agents en plus du compte de démo, %d clients (le client n°3 est le compte de démo, avec son historique)" % len(clients))
    inserer("utilisateur", cols_u, lignes)

    w("-- Catégories")
    cat_id = {c: i for i, c in enumerate(CATEGORIES, start=1)}
    inserer("categorie", ["id", "libelle"], ["(%d, %s)" % (i, q(c)) for c, i in cat_id.items()])

    w("-- Véhicules (statut actuel : LOUE = location en cours, MAINTENANCE = en atelier)")
    lignes = []
    for v in vehicules:
        lignes.append("(%d, %d, %s, %s, %s, %s, %s, %d, %s, %d, %s, %s, 1)" % (
            v["id"], cat_id[v["cat"]], q(v["marque"]), q(v["modele"]), q(v["plaque"]), q(v["carb"]),
            q(v["boite"]), v["places"], v["tarif"], v["km"], q(photo_vehicule(v["id"])), q(v["statut"])))
    inserer("vehicule", ["id", "id_categorie", "marque", "modele", "immatriculation", "carburant", "boite",
                         "nb_places", "tarif_journalier", "kilometrage", "photo", "statut", "actif"], lignes)

    w("-- Équipements optionnels")
    inserer("equipement", ["id", "libelle", "prix_journalier"],
            ["(%d, %s, %s)" % (equip_id[lib], q(lib), arrondi(p)) for lib, p in EQUIPEMENTS])

    w("-- Journal de maintenance (%d opérations)" % len(maintenances))
    inserer("maintenance", ["id", "id_vehicule", "date_operation", "type_operation", "cout", "kilometrage"],
            ["(%d, %d, %s, %s, %s, %d)" % (m["id"], m["veh"]["id"], dd(m["date"]), q(m["type"]), arrondi(m["cout"]), m["km"])
             for m in maintenances])

    w("-- Réservations (%d : annulées, converties en location, et à venir)" % len(reservations))
    inserer("reservation", ["id", "id_client", "id_vehicule", "date_debut", "date_fin", "statut", "date_creation", "date_annulation"],
            ["(%d, %d, %d, %s, %s, %s, %s, %s)" % (
                r["id"], r["client"]["id"], r["veh"]["id"], dd(r["d0"]), dd(r["d1"]), q(r["statut"]), dt(r["cree"]),
                nul(r["annulee_le"], dt)) for r in reservations], taille=250)

    w("-- Équipements choisis par réservation (prix figé au moment de la réservation)")
    lignes = ["(%d, %d, %s)" % (r["id"], equip_id[lib], arrondi(equip_prix[lib]))
              for r in reservations for lib in r["equip"]]
    inserer("reservation_equipement", ["id_reservation", "id_equipement", "prix_applique"], lignes, taille=300)

    w("-- Locations (%d dont %d en cours)" % (len(locations), sum(1 for l in locations if l["retour"] is None)))
    inserer("location", ["id", "id_reservation", "id_agent", "date_depart", "date_retour_prevue", "date_retour_reelle",
                         "km_depart", "km_retour", "niveau_carburant_depart", "niveau_carburant_retour"],
            ["(%d, %d, %d, %s, %s, %s, %d, %s, %d, %s)" % (
                l["id"], l["res"]["id"], l["agent"], dt(l["depart"]), dd(l["prevue"]), nul(l["retour"], dt),
                l["km_dep"], nul(l["km_ret"]), l["carb_dep"], nul(l["carb_ret"])) for l in locations], taille=250)

    w("-- Factures (%d) : formule Option B, voir en-tête de sql/generate_seed.py" % len(factures))
    inserer("facture", ["id", "id_location", "montant_ht", "tva", "penalites", "total", "date_emission"],
            ["(%d, %d, %s, %s, %s, %s, %s)" % (f["id"], f["loc"]["id"], f["ht"], f["tva"], f["pen"], f["total"], dt(f["emission"]))
             for f in factures], taille=250)
    w("COMMIT;")

    Path(args.out).write_text("\n".join(sortie) + "\n", encoding="utf-8")

    # ------------------------------------------------------------------ résumé
    terminees = [l for l in locations if l["retour"] is not None]
    en_retard = [f for f in factures if f["pen"] > 0]
    annulees = [r for r in reservations if r["statut"] == "ANNULEE"]
    futures = [r for r in reservations if r["statut"] == "CONFIRMEE"]
    print("Fichier écrit : %s" % args.out, file=sys.stderr)
    print("  période             : %s -> %s" % (debut, aujourdhui), file=sys.stderr)
    print("  clients / véhicules : %d / %d" % (len(clients), len(vehicules)), file=sys.stderr)
    print("  locations           : %d (terminées %d, en cours %d)" % (len(locations), len(terminees), len(locations) - len(terminees)), file=sys.stderr)
    print("  retards             : %d (%.1f %% des locations terminées)" % (len(en_retard), 100.0 * len(en_retard) / max(1, len(terminees))), file=sys.stderr)
    print("  réservations        : %d (annulées %d, à venir %d)" % (len(reservations), len(annulees), len(futures)), file=sys.stderr)
    print("  maintenance         : %d opérations" % len(maintenances), file=sys.stderr)
    print("  demande perdue (aucun véhicule libre) : %d" % perdues, file=sys.stderr)
    if len(terminees) < 1000:
        print("ATTENTION : moins de 1 000 locations terminées, augmentez --base.", file=sys.stderr)
        sys.exit(1)


if __name__ == "__main__":
    main()

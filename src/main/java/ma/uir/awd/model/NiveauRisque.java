package ma.uir.awd.model;

/**
 * Niveau de risque de retard affiché à l'agent (toujours présenté comme une prédiction).
 * ELEVE = probabilité au-dessus du seuil de décision évalué sur le jeu de test (F1, précision, rappel).
 */
public enum NiveauRisque {
    FAIBLE("faible"),
    ELEVE("élevé");

    private final String libelle;

    NiveauRisque(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }
}

<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<h1>Paramètres globaux</h1>
<section class="card narrow">
    <s:form action="parametreSave" namespace="/admin" method="post">
        <label for="tvaPourcent">Taux de TVA (%)</label>
        <s:textfield id="tvaPourcent" name="tvaPourcent" inputmode="decimal"/>
        <s:fielderror fieldName="tvaPourcent" cssClass="field-error"/>
        <p class="muted">Appliqué au montant HT et aux pénalités de chaque facture. Entre 0 et 100.</p>

        <label for="penalitePourcent">Pénalité de retard (% du tarif journalier, par jour)</label>
        <s:textfield id="penalitePourcent" name="penalitePourcent" inputmode="decimal"/>
        <s:fielderror fieldName="penalitePourcent" cssClass="field-error"/>
        <p class="muted">Exemple : 10 % d'un véhicule à 400 MAD/jour = 40 MAD HT par jour de retard. Entre 0 et 200.</p>

        <button type="submit" class="btn">Enregistrer</button>
    </s:form>
    <p class="muted">Les factures déjà émises gardent leurs montants : seuls les prochains retours utilisent les nouveaux taux.</p>
</section>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

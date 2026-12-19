<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<div class="titre-ligne">
    <h1>Modèle de risque de retard</h1>
    <form method="post" action="${ctx}/admin/mlEntrainer"
          onsubmit="this.querySelector('button').disabled=true; this.querySelector('button').textContent='Entraînement…';">
        <button type="submit" class="btn">Ré-entraîner le modèle</button>
    </form>
</div>
<p class="muted">Classification : pour chaque réservation, probabilité que le véhicule soit rendu après la date prévue.
    Affiché à l'agent au moment du départ. Variables connues au départ uniquement : âge du conducteur et ancienneté du permis (valeur et logarithme),
    durée prévue, nombre d'équipements, tarif journalier, catégorie du véhicule.</p>

<c:set var="d" value="${dernier}"/>
<c:choose>
<c:when test="${empty d}">
    <div class="alert alert-error">Aucun entraînement enregistré : il faut au moins 100 locations clôturées.</div>
</c:when>
<c:otherwise>
<section class="card">
    <h2>Dernier entraînement</h2>
    <p class="muted">${d.dateExecution} · <c:out value="${d.algorithme}"/><br><c:out value="${d.decoupage}"/>
        · ${d.nbTrain} locations d'apprentissage, ${d.nbTest} de test
        (<fmt:formatNumber value="${d.tauxRetardTest * 100}" maxFractionDigits="1"/> % de retards dans le test).</p>
    <div class="table-wrap"><table class="table">
        <thead><tr><th>Métrique (jeu de test)</th><th>Modèle</th><th>Baseline « jamais en retard »</th></tr></thead>
        <tbody>
        <tr><td><strong>AUC</strong> (classement des réservations, 0,5 = hasard)</td>
            <td><strong><fmt:formatNumber value="${d.scoreModele}" minFractionDigits="3" maxFractionDigits="3"/></strong></td>
            <td><fmt:formatNumber value="${d.scoreBaseline}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
        <tr><td>F1 de la classe « retard » (seuil <fmt:formatNumber value="${d.seuil * 100}" maxFractionDigits="1"/> %)</td>
            <td><fmt:formatNumber value="${d.f1Modele}" minFractionDigits="3" maxFractionDigits="3"/></td>
            <td><fmt:formatNumber value="${d.f1Baseline}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
        <tr><td>Précision / rappel au même seuil</td>
            <td><fmt:formatNumber value="${d.precisionModele}" minFractionDigits="3" maxFractionDigits="3"/> /
                <fmt:formatNumber value="${d.rappelModele}" minFractionDigits="3" maxFractionDigits="3"/></td>
            <td>0 / 0</td></tr>
        </tbody>
    </table></div>
    <p class="muted">Le seuil « risque élevé » est choisi sur l'apprentissage (F1 maximal) ; le test n'est jamais utilisé pour régler le modèle.
        Pour l'agent : risque <em>élevé</em> au-dessus de ce seuil, <em>faible</em> en dessous ; ce sont exactement les décisions évaluées par le F1 ci-dessus.</p>
</section>

<section class="card">
    <h2>Le modèle retrouve-t-il les motifs injectés ?</h2>
    <p class="muted">Le générateur de données (sql/generate_seed.py) augmente la probabilité de retard pour les moins de 25 ans (+20 points),
        les 25-29 ans (+6), les permis de moins de 2 ans (+12) et les locations de 8 jours ou plus (+6). Jeu de test uniquement.
        Les longues locations sont surtout prises par des profils peu risqués (aucun conducteur de moins de 25 ans) :
        l'effet de la durée n'est visible qu'à profil comparable (dernières lignes).</p>
    <div class="table-wrap"><table class="table">
        <thead><tr><th>Variable</th><th>Groupe</th><th>Locations</th><th>Retards observés</th><th>Risque moyen prédit</th></tr></thead>
        <tbody><c:forEach var="m" items="${motifs}">
            <tr><td><c:out value="${m.motif}"/></td><td><c:out value="${m.groupe}"/></td><td>${m.nb}</td>
                <td>${m.tauxObservePct} %</td><td><span class="prediction">${m.risqueMoyenPreditPct} %</span></td></tr>
        </c:forEach></tbody>
    </table></div>
</section>

<c:if test="${not empty description}">
<section class="card">
    <details><summary>Coefficients du modèle (sortie Weka)</summary>
        <p class="muted">Coefficients de la classe « oui » (en retard). Un rapport de cotes (odds ratio) supérieur à 1 augmente le risque,
            inférieur à 1 le diminue : par exemple 1,05 pour la durée = +5 % de cote de retard par jour, à profil égal.
            L'âge et le permis apparaissent deux fois (valeur brute et logarithme) : il faut les lire ensemble.</p>
        <pre class="code"><c:out value="${description}"/></pre>
    </details>
</section>
</c:if>

<section class="card">
    <h2>Historique des entraînements</h2>
    <div class="table-wrap"><table class="table">
        <thead><tr><th>Date</th><th>Apprentissage / test</th><th>AUC modèle</th><th>AUC baseline</th><th>F1 modèle</th><th>Seuil</th></tr></thead>
        <tbody><c:forEach var="e" items="${historique}">
            <tr><td>${e.dateExecution}</td><td>${e.nbTrain} / ${e.nbTest}</td>
                <td><fmt:formatNumber value="${e.scoreModele}" minFractionDigits="3" maxFractionDigits="3"/></td>
                <td><fmt:formatNumber value="${e.scoreBaseline}" minFractionDigits="3" maxFractionDigits="3"/></td>
                <td><fmt:formatNumber value="${e.f1Modele}" minFractionDigits="3" maxFractionDigits="3"/></td>
                <td><fmt:formatNumber value="${e.seuil * 100}" maxFractionDigits="1"/> %</td></tr>
        </c:forEach></tbody>
    </table></div>
</section>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

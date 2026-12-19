<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<h1>Départs, retours et historique des locations</h1>
<s:if test="hasFieldErrors()"><div class="alert alert-error">Le kilométrage et le niveau de carburant doivent être des nombres entiers.</div></s:if>
<h2>Réservations confirmées à prendre en charge</h2>
<p class="muted">Le risque de retard est une <strong>prédiction</strong> du modèle ML : il aide à rappeler la date de retour au client, il ne bloque rien. « Élevé » = au-dessus du seuil de décision du modèle.</p>
<div class="table-wrap"><table>
<thead><tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Période</th><th>Risque de retard</th><th>Départ</th></tr></thead>
<tbody>
<c:forEach var="r" items="${reservations}"><c:if test="${r.statut == 'CONFIRMEE'}">
<tr><td>#${r.id}</td><td><c:out value="${r.client.prenom} ${r.client.nom}"/></td><td><c:out value="${r.vehicule.libelle}"/></td><td>${r.dateDebut} → ${r.dateFin}</td>
<td><c:set var="pr" value="${predictions[r.id]}"/><c:choose>
<c:when test="${not empty pr}"><span class="prediction risque-${pr.niveau}" title="Probabilité estimée par le modèle à partir de l'historique de l'agence ; taux de retard moyen : ${pr.pourcentageMoyen} %">risque ${pr.niveau.libelle} (${pr.pourcentage} %)</span></c:when>
<c:otherwise><span class="muted">indisponible</span></c:otherwise></c:choose></td>
<td><form action="${ctx}/agent/depart" method="post" class="inline-form">
<input type="hidden" name="idReservation" value="${r.id}">
<label>Km départ <input name="kmDepart" type="number" min="0" required></label>
<label>Carburant % <input name="carburantDepart" type="number" min="0" max="100" required></label>
<button class="btn" type="submit">Créer le contrat</button>
</form></td></tr>
</c:if></c:forEach>
</tbody></table></div>
<c:if test="${moi.role == 'ADMIN'}">
    <h2>Toutes les réservations (administration)</h2>
    <div class="table-wrap"><table>
        <thead><tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Période</th><th>Statut</th><th>Annulation</th></tr></thead>
        <tbody><c:forEach var="r" items="${reservations}">
            <tr><td>#${r.id}</td><td><c:out value="${r.client.nomComplet}"/></td>
                <td><c:out value="${r.vehicule.libelle}"/></td><td>${r.dateDebut} → ${r.dateFin}</td>
                <td><c:out value="${r.statut}"/></td><td><c:out value="${r.dateAnnulation}"/></td></tr>
        </c:forEach></tbody>
    </table></div>
</c:if>
<h2>Locations en cours et historique</h2>
<div class="table-wrap"><table>
<thead><tr><th>Contrat</th><th>Client</th><th>Véhicule</th><th>Départ</th><th>Retour prévu</th><th>Retour réel / facture</th><th>Action</th></tr></thead>
<tbody>
<c:forEach var="l" items="${locations}">
<tr class="${empty l.dateRetourReelle and l.dateRetourPrevue lt aujourdhui ? 'en-retard' : ''}">
<td>#${l.id}</td><td><c:out value="${l.reservation.client.prenom} ${l.reservation.client.nom}"/></td><td><c:out value="${l.reservation.vehicule.libelle}"/></td>
<td>${l.dateDepart}</td><td>${l.dateRetourPrevue}</td>
<td><c:choose><c:when test="${not empty l.dateRetourReelle}">${l.dateRetourReelle}<br/><strong><fmt:formatNumber value="${l.facture.total}" minFractionDigits="2"/> MAD</strong></c:when><c:otherwise>En cours</c:otherwise></c:choose></td>
<td><c:if test="${empty l.dateRetourReelle}"><form action="${ctx}/agent/retour" method="post" class="inline-form">
<input type="hidden" name="idLocation" value="${l.id}">
<label>Km retour <input name="kmRetour" type="number" min="0" required></label>
<label>Carburant % <input name="carburantRetour" type="number" min="0" max="100" required></label>
<button class="btn" type="submit">Enregistrer retour</button>
</form></c:if></td>
</tr>
</c:forEach>
</tbody></table></div>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

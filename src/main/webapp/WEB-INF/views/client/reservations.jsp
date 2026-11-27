<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<h1>Mes réservations et factures</h1>
<p class="muted">Consultez vos réservations. Une réservation confirmée peut être annulée avant sa conversion en location.</p>
<c:if test="${empty reservations}"><div class="card">Vous n'avez pas encore de réservation.</div></c:if>
<div class="table-wrap"><table>
    <thead><tr><th>N°</th><th>Véhicule</th><th>Période</th><th>Équipements</th><th>Statut</th><th>Facture</th><th>Action</th></tr></thead>
    <tbody>
    <c:forEach var="r" items="${reservations}">
        <tr>
            <td>#${r.id}</td>
            <td><c:out value="${r.vehicule.marque} ${r.vehicule.modele}"/></td>
            <td>${r.dateDebut} au ${r.dateFin}</td>
            <td><c:forEach var="d" items="${r.detailsEquipements}"><c:out value="${d.equipement.libelle}"/> (<fmt:formatNumber value="${d.prixApplique}" minFractionDigits="2"/> MAD/jour)<br></c:forEach><c:if test="${empty r.detailsEquipements}">—</c:if></td>
            <td><span class="statut statut-${r.statut}"><c:out value="${r.statut}"/></span></td>
            <td>
                <c:choose><c:when test="${not empty r.location and not empty r.location.facture}">
                    HT : <fmt:formatNumber value="${r.location.facture.montantHt}" minFractionDigits="2"/> MAD<br>
                    Pénalités : <fmt:formatNumber value="${r.location.facture.penalites}" minFractionDigits="2"/> MAD<br>
                    TVA : <fmt:formatNumber value="${r.location.facture.tva}" minFractionDigits="2"/> MAD<br>
                    <strong>Total : <fmt:formatNumber value="${r.location.facture.total}" minFractionDigits="2"/> MAD</strong>
                </c:when><c:otherwise>Pas encore émise</c:otherwise></c:choose>
            </td>
            <td><c:if test="${r.statut == 'CONFIRMEE'}">
                <form action="${ctx}/client/annuler" method="post">
                    <input type="hidden" name="idReservation" value="${r.id}">
                    <button type="submit" class="btn btn-danger" onclick="return confirm('Annuler cette réservation ?')">Annuler</button>
                </form>
            </c:if></td>
        </tr>
    </c:forEach>
    </tbody>
</table></div>
<p><a class="btn" href="${ctx}/recherche">Rechercher un véhicule</a></p>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<fmt:setLocale value="fr_FR"/>
<h1>Véhicules</h1>
<p><a class="btn" href="${ctx}/agent/vehiculeEdit">Nouveau véhicule</a></p>

<div class="table-wrap">
<table class="table">
    <thead>
    <tr>
        <th></th><th>Véhicule</th><th>Plaque</th><th>Catégorie</th><th>Carburant</th><th>Boîte</th>
        <th>Places</th><th>Tarif / jour</th><th>Km</th><th>Statut</th><th></th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="v" items="${vehicules}">
        <tr>
            <td>
                <c:if test="${not empty v.photo}">
                    <img class="thumb" src="${ctx}/vehiculePhoto?id=${v.id}" alt="">
                </c:if>
            </td>
            <td><strong><c:out value="${v.marque} ${v.modele}"/></strong></td>
            <td><c:out value="${v.immatriculation}"/></td>
            <td><c:out value="${v.categorie.libelle}"/></td>
            <td><c:out value="${v.carburant}"/></td>
            <td><c:out value="${v.boite}"/></td>
            <td>${v.nbPlaces}</td>
            <td><fmt:formatNumber value="${v.tarifJournalier}" minFractionDigits="2" maxFractionDigits="2"/> MAD</td>
            <td><fmt:formatNumber value="${v.kilometrage}" maxFractionDigits="0"/></td>
            <td><span class="statut statut-${v.statut}"><c:out value="${v.statut}"/></span></td>
            <td class="actions">
                <a href="${ctx}/agent/vehiculeEdit?id=${v.id}">Modifier</a>
                <a href="${ctx}/agent/maintenance?id=${v.id}">Maintenance</a>
                <form method="post" action="${ctx}/agent/vehiculeDelete" class="inline"
                      onsubmit="return confirm('Supprimer ce véhicule ? Son historique est conservé.');">
                    <input type="hidden" name="id" value="${v.id}">
                    <button type="submit" class="link danger">Supprimer</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty vehicules}">
        <tr><td colspan="11">Aucun véhicule.</td></tr>
    </c:if>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

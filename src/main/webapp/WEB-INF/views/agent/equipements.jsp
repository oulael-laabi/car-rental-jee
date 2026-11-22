<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<fmt:setLocale value="fr_FR"/>
<h1>Équipements optionnels</h1>
<p><a class="btn" href="${ctx}/agent/equipementEdit">Nouvel équipement</a></p>

<table class="table">
    <thead><tr><th>#</th><th>Équipement</th><th>Prix / jour</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="e" items="${equipements}">
        <tr>
            <td>${e.id}</td>
            <td><c:out value="${e.libelle}"/></td>
            <td><fmt:formatNumber value="${e.prixJournalier}" minFractionDigits="2" maxFractionDigits="2"/> MAD</td>
            <td class="actions">
                <a href="${ctx}/agent/equipementEdit?id=${e.id}">Modifier</a>
                <form method="post" action="${ctx}/agent/equipementDelete" class="inline"
                      onsubmit="return confirm('Supprimer cet équipement ?');">
                    <input type="hidden" name="id" value="${e.id}">
                    <button type="submit" class="link danger">Supprimer</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty equipements}">
        <tr><td colspan="4">Aucun équipement.</td></tr>
    </c:if>
    </tbody>
</table>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

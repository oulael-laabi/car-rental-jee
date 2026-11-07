<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<h1>Catégories de véhicules</h1>
<p><a class="btn" href="${ctx}/admin/categorieEdit">Nouvelle catégorie</a></p>

<table class="table">
    <thead><tr><th>#</th><th>Libellé</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="cat" items="${categories}">
        <tr>
            <td>${cat.id}</td>
            <td><c:out value="${cat.libelle}"/></td>
            <td class="actions">
                <a href="${ctx}/admin/categorieEdit?id=${cat.id}">Modifier</a>
                <form method="post" action="${ctx}/admin/categorieDelete" class="inline"
                      onsubmit="return confirm('Supprimer cette catégorie ?');">
                    <input type="hidden" name="id" value="${cat.id}">
                    <button type="submit" class="link danger">Supprimer</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty categories}">
        <tr><td colspan="3">Aucune catégorie.</td></tr>
    </c:if>
    </tbody>
</table>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<h1>Utilisateurs</h1>
<form method="get" action="${ctx}/admin/utilisateurs" class="inline-form">
    <label>Rôle
        <select name="filtreRole" onchange="this.form.submit()">
            <option value="">Tous</option>
            <c:forEach var="r" items="${roles}">
                <option value="${r}" ${filtreRole == r.name() ? 'selected' : ''}>${r}</option>
            </c:forEach>
        </select>
    </label>
    <noscript><button class="btn" type="submit">Filtrer</button></noscript>
</form>
<p><a class="btn" href="${ctx}/admin/utilisateurEdit">Nouvel utilisateur</a></p>

<div class="table-wrap"><table class="table">
    <thead><tr><th>#</th><th>Nom</th><th>E-mail</th><th>Rôle</th><th>Téléphone</th><th>Statut</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="u" items="${utilisateurs}">
        <tr class="${u.actif ? '' : 'inactif'}">
            <td>${u.id}</td>
            <td><c:out value="${u.nomComplet}"/></td>
            <td><c:out value="${u.email}"/></td>
            <td><span class="statut role-${u.role}">${u.role}</span></td>
            <td><c:out value="${u.telephone}"/></td>
            <td>${u.actif ? 'Actif' : 'Désactivé'}</td>
            <td class="actions">
                <a href="${ctx}/admin/utilisateurEdit?id=${u.id}">Modifier</a>
                <c:choose>
                    <c:when test="${u.actif}">
                        <c:if test="${u.id != moi.id}">
                        <form method="post" action="${ctx}/admin/utilisateurDesactiver" class="inline"
                              onsubmit="return confirm('Désactiver ce compte ? La personne ne pourra plus se connecter.');">
                            <input type="hidden" name="id" value="${u.id}">
                            <input type="hidden" name="filtreRole" value="<c:out value='${filtreRole}'/>">
                            <button type="submit" class="link danger">Désactiver</button>
                        </form>
                        </c:if>
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${ctx}/admin/utilisateurActiver" class="inline">
                            <input type="hidden" name="id" value="${u.id}">
                            <input type="hidden" name="filtreRole" value="<c:out value='${filtreRole}'/>">
                            <button type="submit" class="link">Réactiver</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty utilisateurs}">
        <tr><td colspan="7">Aucun utilisateur.</td></tr>
    </c:if>
    </tbody>
</table></div>
<p class="muted">Un compte n'est jamais supprimé : ses réservations, locations et factures restent dans l'historique. Désactivé, il ne peut plus se connecter.</p>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

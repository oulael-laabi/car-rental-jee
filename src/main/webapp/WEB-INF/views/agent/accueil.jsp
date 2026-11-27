<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<h1>Espace agent</h1>
<p>Bienvenue, <c:out value="${moi.prenom}"/>.</p>
<p><a class="btn" href="${ctx}/agent/locations">Départs, retours et historique</a></p>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<h1>Espace admin</h1>
<p>Bienvenue, <c:out value="${moi.prenom}"/>.</p>
<p><a class="btn" href="${ctx}/agent/locations">Historique global des locations</a></p>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

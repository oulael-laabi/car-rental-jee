<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<h1>Espace client</h1>
<p>Bienvenue, <c:out value="${moi.prenom}"/>.</p>
<p><a class="btn" href="${ctx}/recherche">Rechercher un véhicule</a> <a class="btn btn-secondary" href="${ctx}/client/reservations">Mes réservations et factures</a></p>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

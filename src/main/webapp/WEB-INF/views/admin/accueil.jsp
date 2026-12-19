<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<div class="titre-ligne">
    <h1>Tableau de bord</h1>
    <nav class="segments" aria-label="Période">
        <c:forEach var="p" items="${periodes}">
            <a href="${ctx}/admin/accueil?periode=${p}" class="${p == periode ? 'actif' : ''}">${p} mois</a>
        </c:forEach>
    </nav>
</div>

<c:set var="t" value="${tableau}"/>
<div class="kpis">
    <div class="kpi"><span class="kpi-label">Chiffre d'affaires HT</span>
        <span class="kpi-val"><fmt:formatNumber value="${t.chiffreAffairesHt}" maxFractionDigits="0"/> MAD</span>
        <span class="kpi-sous">${t.nbMois} derniers mois</span></div>
    <div class="kpi"><span class="kpi-label">Encaissé TTC</span>
        <span class="kpi-val"><fmt:formatNumber value="${t.chiffreAffairesTtc}" maxFractionDigits="0"/> MAD</span>
        <span class="kpi-sous">TVA comprise</span></div>
    <div class="kpi"><span class="kpi-label">Factures</span>
        <span class="kpi-val">${t.nbFactures}</span>
        <span class="kpi-sous">panier moyen <fmt:formatNumber value="${t.panierMoyenHt}" maxFractionDigits="0"/> MAD HT</span></div>
    <div class="kpi"><span class="kpi-label">Locations en cours</span>
        <span class="kpi-val">${t.locationsEnCours}</span>
        <span class="kpi-sous ${t.locationsEnRetard > 0 ? 'danger' : ''}">dont ${t.locationsEnRetard} en retard</span></div>
</div>

<section class="card">
    <h2>Chiffre d'affaires HT par mois</h2>
    <p class="muted">Location + équipements + pénalités de retard, hors TVA, d'après la date d'émission des factures.</p>
    <div class="colchart${fn:length(t.parMois) > 12 ? ' dense' : ''}" role="img" aria-label="Chiffre d'affaires HT par mois (détail dans le tableau ci-dessous)">
        <c:forEach var="m" items="${t.parMois}">
            <div class="col">
                <div class="col-zone">
                    <div class="col-barre" style="height:${m.pourcentageBarre}%"></div>
                    <div class="tip"><strong><c:out value="${m.libelle}"/></strong><br>
                        <fmt:formatNumber value="${m.montantHt}" maxFractionDigits="0"/> MAD HT<br>${m.nbFactures} factures</div>
                </div>
                <span class="col-label"><c:out value="${m.libelle}"/></span>
            </div>
        </c:forEach>
    </div>
    <details>
        <summary>Voir le tableau</summary>
        <div class="table-wrap"><table class="table">
            <thead><tr><th>Mois</th><th>Factures</th><th>CA HT (MAD)</th><th>TTC (MAD)</th></tr></thead>
            <tbody><c:forEach var="m" items="${t.parMois}">
                <tr><td><c:out value="${m.libelle}"/></td><td>${m.nbFactures}</td>
                    <td><fmt:formatNumber value="${m.montantHt}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td><fmt:formatNumber value="${m.total}" minFractionDigits="2" maxFractionDigits="2"/></td></tr>
            </c:forEach></tbody>
        </table></div>
    </details>
</section>

<section class="card">
    <h2>Chiffre d'affaires HT par catégorie</h2>
    <p class="muted">Même période (${t.nbMois} mois), catégorie du véhicule loué.</p>
    <c:if test="${empty t.parCategorie}"><p>Aucune facture sur la période.</p></c:if>
    <div class="barchart">
        <c:forEach var="c" items="${t.parCategorie}">
            <div class="bar-ligne" title="<c:out value='${c.libelle}'/> : ${c.nbFactures} factures">
                <span class="bar-nom"><c:out value="${c.libelle}"/></span>
                <span class="bar-piste"><span class="bar-barre" style="width:${c.pourcentageBarre}%"></span></span>
                <span class="bar-val"><fmt:formatNumber value="${c.montantHt}" maxFractionDigits="0"/> MAD</span>
            </div>
        </c:forEach>
    </div>
    <details>
        <summary>Voir le tableau</summary>
        <div class="table-wrap"><table class="table">
            <thead><tr><th>Catégorie</th><th>Factures</th><th>CA HT (MAD)</th><th>TTC (MAD)</th></tr></thead>
            <tbody><c:forEach var="c" items="${t.parCategorie}">
                <tr><td><c:out value="${c.libelle}"/></td><td>${c.nbFactures}</td>
                    <td><fmt:formatNumber value="${c.montantHt}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td><fmt:formatNumber value="${c.total}" minFractionDigits="2" maxFractionDigits="2"/></td></tr>
            </c:forEach></tbody>
        </table></div>
    </details>
</section>

<p><a class="btn" href="${ctx}/agent/locations">Historique global des locations</a>
   <a class="btn btn-secondary" href="${ctx}/admin/ml">Modèle de risque de retard</a></p>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

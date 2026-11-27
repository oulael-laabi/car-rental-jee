<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<fmt:setLocale value="fr_FR"/>
<c:set var="staff" value="${not empty moi and moi.role != 'CLIENT'}"/>
<h1>Rechercher un véhicule</h1>

<section class="card">
    <s:form action="recherche" namespace="/" method="get">
        <div class="filtres">
            <div>
                <label for="categorieId">Catégorie</label>
                <s:select id="categorieId" name="categorieId" list="categories" listKey="id" listValue="libelle"
                          headerKey="" headerValue="Toutes"/>
                <s:fielderror fieldName="categorieId" cssClass="field-error"/>
            </div>
            <div>
                <label for="carburant">Carburant</label>
                <s:select id="carburant" name="carburant" list="carburants" headerKey="" headerValue="Tous"/>
                <s:fielderror fieldName="carburant" cssClass="field-error"/>
            </div>
            <div>
                <label for="boite">Boîte de vitesses</label>
                <s:select id="boite" name="boite" list="boites" headerKey="" headerValue="Toutes"/>
                <s:fielderror fieldName="boite" cssClass="field-error"/>
            </div>
            <div>
                <label for="prixMin">Prix minimum par jour (MAD)</label>
                <s:textfield id="prixMin" name="prixMin" type="number" min="0" step="1"/>
                <s:fielderror fieldName="prixMin" cssClass="field-error"/>
            </div>
            <div>
                <label for="prixMax">Prix maximum par jour (MAD)</label>
                <s:textfield id="prixMax" name="prixMax" type="number" min="0" step="1"/>
                <s:fielderror fieldName="prixMax" cssClass="field-error"/>
            </div>
            <div>
                <label for="debut">Du</label>
                <s:textfield id="debut" name="debut" type="date" min="%{aujourdhui}"/>
                <s:fielderror fieldName="debut" cssClass="field-error"/>
            </div>
            <div>
                <label for="fin">Au (jour de retour)</label>
                <s:textfield id="fin" name="fin" type="date" min="%{aujourdhui}"/>
                <s:fielderror fieldName="fin" cssClass="field-error"/>
            </div>
        </div>
        <p class="muted">Indiquez une période pour ne voir que les véhicules libres tous les jours choisis.
            Les véhicules en maintenance ne sont jamais proposés.</p>
        <button type="submit" class="btn">Rechercher</button>
        <a href="${ctx}/recherche">Réinitialiser</a>
    </s:form>
</section>

<c:if test="${recherche}">
    <h2>
        <c:out value="${resultats.size()}"/> véhicule<c:if test="${resultats.size() > 1}">s</c:if>
        <c:if test="${avecPeriode}"> disponible<c:if test="${resultats.size() > 1}">s</c:if> sur la période</c:if>
    </h2>

    <c:if test="${empty resultats}">
        <p>Aucun véhicule ne correspond à ces critères. Essayez d'élargir la période, le budget ou les filtres.</p>
    </c:if>

    <div class="catalogue">
        <c:forEach var="v" items="${resultats}">
            <article class="vcard" data-id="${v.id}">
                <c:choose>
                    <c:when test="${not empty v.photo}">
                        <img src="${ctx}/vehiculePhoto?id=${v.id}" alt="<c:out value='${v.marque} ${v.modele}'/>">
                    </c:when>
                    <c:otherwise>
                        <div class="vcard-nophoto">Pas de photo</div>
                    </c:otherwise>
                </c:choose>
                <div class="vcard-body">
                    <h3><c:out value="${v.marque} ${v.modele}"/></h3>
                    <p class="muted">
                        <c:out value="${v.categorie.libelle}"/> &middot; <c:out value="${v.carburant}"/>
                        &middot; <c:out value="${v.boite}"/> &middot; ${v.nbPlaces} places
                    </p>
                    <p class="prix"><fmt:formatNumber value="${v.tarifJournalier}" minFractionDigits="2" maxFractionDigits="2"/> MAD / jour</p>
                    <c:if test="${avecPeriode}">
                        <p class="muted">Estimation pour <c:out value="${jours}"/> jour<c:if test="${jours > 1}">s</c:if> :
                            <strong><fmt:formatNumber value="${jours * v.tarifJournalier}" minFractionDigits="2" maxFractionDigits="2"/> MAD</strong>
                            (équipements en plus)</p>
                    </c:if>
                    <c:if test="${staff}">
                        <p class="muted">Plaque <c:out value="${v.immatriculation}"/> &middot;
                            <fmt:formatNumber value="${v.kilometrage}" maxFractionDigits="0"/> km &middot;
                            <span class="statut statut-${v.statut}"><c:out value="${v.statut}"/></span></p>
                    </c:if>
                    <c:if test="${not empty moi and moi.role == 'CLIENT'}">
                        <c:choose>
                            <c:when test="${avecPeriode}">
                                <form action="${ctx}/client/reserver" method="post" class="booking-form">
                                    <input type="hidden" name="idVehicule" value="${v.id}">
                                    <input type="hidden" name="debut" value="${debut}">
                                    <input type="hidden" name="fin" value="${fin}">
                                    <p><strong>Équipements optionnels</strong></p>
                                    <c:forEach var="e" items="${equipements}">
                                        <label class="check-option"><input type="checkbox" name="idsEquipements" value="${e.id}">
                                            <c:out value="${e.libelle}"/> (+<fmt:formatNumber value="${e.prixJournalier}" minFractionDigits="2"/> MAD/jour)</label>
                                    </c:forEach>
                                    <button type="submit" class="btn">Réserver ce véhicule</button>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <p class="muted">Choisissez les dates de départ et de retour pour réserver.</p>
                            </c:otherwise>
                        </c:choose>
                    </c:if>
                    <c:if test="${empty moi}">
                        <p><a class="btn btn-secondary" href="${ctx}/login">Connectez-vous pour réserver</a></p>
                    </c:if>
                </div>
            </article>
        </c:forEach>
    </div>
</c:if>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

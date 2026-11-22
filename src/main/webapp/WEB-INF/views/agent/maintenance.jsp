<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<fmt:setLocale value="fr_FR"/>
<c:choose>
<c:when test="${empty vehicule}">
    <h1>Maintenance</h1>
    <p><a href="${ctx}/agent/vehicules">&larr; Retour aux véhicules</a></p>
</c:when>
<c:otherwise>
    <h1>Maintenance : <c:out value="${vehicule.marque} ${vehicule.modele}"/></h1>

    <section class="card">
        <p>
            Plaque <strong><c:out value="${vehicule.immatriculation}"/></strong>
            &middot; Statut <span class="statut statut-${vehicule.statut}"><c:out value="${vehicule.statut}"/></span>
            &middot; <fmt:formatNumber value="${vehicule.kilometrage}" maxFractionDigits="0"/> km
        </p>
        <c:choose>
            <c:when test="${vehicule.statut == 'DISPONIBLE'}">
                <form method="post" action="${ctx}/agent/maintenanceDebut"
                      onsubmit="return confirm('Mettre ce véhicule en maintenance ? Il ne pourra plus être réservé.');">
                    <input type="hidden" name="id" value="${vehicule.id}">
                    <button type="submit" class="btn btn-warn">Mettre en maintenance</button>
                </form>
            </c:when>
            <c:when test="${vehicule.statut == 'MAINTENANCE'}">
                <p class="muted">Ce véhicule est en maintenance : il ne peut pas être réservé.
                    Enregistrez l'opération réalisée pour le remettre en service.</p>
            </c:when>
            <c:otherwise>
                <p class="muted">Ce véhicule est actuellement loué : la mise en maintenance sera possible après son retour.</p>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="card">
        <h2>Nouvelle opération</h2>
        <s:form action="maintenanceSave" namespace="/agent" method="post">
            <s:hidden name="id"/>
            <div class="grid2">
                <div>
                    <label for="dateOperation">Date</label>
                    <s:textfield id="dateOperation" name="dateOperation" type="date"/>
                    <s:fielderror fieldName="dateOperation" cssClass="field-error"/>
                </div>
                <div>
                    <label for="typeOperation">Type d'opération</label>
                    <s:textfield id="typeOperation" name="typeOperation" maxlength="100"/>
                    <s:fielderror fieldName="typeOperation" cssClass="field-error"/>
                </div>
                <div>
                    <label for="cout">Coût (MAD)</label>
                    <s:textfield id="cout" name="cout" type="number" min="0" step="0.01"/>
                    <s:fielderror fieldName="cout" cssClass="field-error"/>
                </div>
                <div>
                    <label for="kilometrage">Kilométrage</label>
                    <s:textfield id="kilometrage" name="kilometrage" type="number" min="0"/>
                    <s:fielderror fieldName="kilometrage" cssClass="field-error"/>
                </div>
            </div>
            <c:choose>
                <c:when test="${vehicule.statut == 'MAINTENANCE'}">
                    <button type="submit" name="terminer" value="true" class="btn">Enregistrer et remettre en service</button>
                    <button type="submit" class="btn btn-secondary">Enregistrer sans changer le statut</button>
                </c:when>
                <c:otherwise>
                    <button type="submit" class="btn">Ajouter au journal</button>
                </c:otherwise>
            </c:choose>
        </s:form>
    </section>

    <h2>Journal de maintenance</h2>
    <table class="table">
        <thead><tr><th>Date</th><th>Opération</th><th>Coût</th><th>Km</th></tr></thead>
        <tbody>
        <c:set var="total" value="0"/>
        <c:forEach var="op" items="${operations}">
            <c:set var="total" value="${total + op.cout}"/>
            <tr>
                <td><c:out value="${op.dateOperation}"/></td>
                <td><c:out value="${op.typeOperation}"/></td>
                <td><fmt:formatNumber value="${op.cout}" minFractionDigits="2" maxFractionDigits="2"/> MAD</td>
                <td><fmt:formatNumber value="${op.kilometrage}" maxFractionDigits="0"/></td>
            </tr>
        </c:forEach>
        <c:if test="${empty operations}">
            <tr><td colspan="4">Aucune opération enregistrée.</td></tr>
        </c:if>
        </tbody>
        <c:if test="${not empty operations}">
            <tfoot>
            <tr><th colspan="2">Coût total</th>
                <th colspan="2"><fmt:formatNumber value="${total}" minFractionDigits="2" maxFractionDigits="2"/> MAD</th></tr>
            </tfoot>
        </c:if>
    </table>
    <p><a href="${ctx}/agent/vehicules">&larr; Retour aux véhicules</a></p>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<h1><c:choose><c:when test="${empty id}">Nouvel utilisateur</c:when><c:otherwise>Modifier l'utilisateur</c:otherwise></c:choose></h1>
<section class="card wide">
    <s:form action="utilisateurSave" namespace="/admin" method="post">
        <s:hidden name="id"/>
        <div class="grid2">
            <div>
                <label for="nom">Nom *</label>
                <s:textfield id="nom" name="nom" maxlength="100"/>
                <s:fielderror fieldName="nom" cssClass="field-error"/>
            </div>
            <div>
                <label for="prenom">Prénom *</label>
                <s:textfield id="prenom" name="prenom" maxlength="100"/>
                <s:fielderror fieldName="prenom" cssClass="field-error"/>
            </div>
            <div>
                <label for="email">E-mail *</label>
                <s:textfield id="email" name="email" type="email" maxlength="190"/>
                <s:fielderror fieldName="email" cssClass="field-error"/>
            </div>
            <div>
                <label for="role">Rôle *</label>
                <s:select id="role" name="role" list="roles"/>
                <s:fielderror fieldName="role" cssClass="field-error"/>
            </div>
            <div>
                <label for="telephone">Téléphone</label>
                <s:textfield id="telephone" name="telephone" maxlength="30"/>
            </div>
            <div>
                <label for="motDePasse">Mot de passe <c:out value="${empty id ? '*' : ''}"/></label>
                <s:password id="motDePasse" name="motDePasse" autocomplete="new-password"/>
                <s:fielderror fieldName="motDePasse" cssClass="field-error"/>
                <c:if test="${not empty id}"><p class="muted">Laisser vide pour conserver le mot de passe actuel.</p></c:if>
            </div>
            <div>
                <label for="dateNaissance">Date de naissance (clients *)</label>
                <s:textfield id="dateNaissance" name="dateNaissance" type="date"/>
                <s:fielderror fieldName="dateNaissance" cssClass="field-error"/>
            </div>
            <div>
                <label for="datePermis">Date du permis (clients *)</label>
                <s:textfield id="datePermis" name="datePermis" type="date"/>
                <s:fielderror fieldName="datePermis" cssClass="field-error"/>
            </div>
        </div>
        <p class="muted">Pour un client, l'âge et l'ancienneté du permis servent aussi au modèle de risque de retard.</p>
        <button type="submit" class="btn">Enregistrer</button>
        <a href="${ctx}/admin/utilisateurs">Annuler</a>
    </s:form>
</section>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

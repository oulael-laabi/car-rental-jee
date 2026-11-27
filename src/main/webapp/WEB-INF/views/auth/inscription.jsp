<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<section class="card narrow">
    <h1>Créer un compte client</h1>
    <p class="muted">Tous les champs marqués d'un astérisque sont obligatoires.</p>
    <s:form action="inscrire" namespace="/" method="post">
        <label for="nom">Nom *</label>
        <s:textfield id="nom" name="nom" maxlength="100" autocomplete="family-name"/>
        <s:fielderror fieldName="nom" cssClass="field-error"/>

        <label for="prenom">Prénom *</label>
        <s:textfield id="prenom" name="prenom" maxlength="100" autocomplete="given-name"/>
        <s:fielderror fieldName="prenom" cssClass="field-error"/>

        <label for="email">Adresse e-mail *</label>
        <s:textfield id="email" name="email" type="email" maxlength="190" autocomplete="email"/>
        <s:fielderror fieldName="email" cssClass="field-error"/>

        <label for="telephone">Téléphone</label>
        <s:textfield id="telephone" name="telephone" maxlength="30" autocomplete="tel"/>

        <label for="dateNaissance">Date de naissance *</label>
        <s:textfield id="dateNaissance" name="dateNaissance" type="date"/>
        <s:fielderror fieldName="dateNaissance" cssClass="field-error"/>

        <label for="datePermis">Date d'obtention du permis *</label>
        <s:textfield id="datePermis" name="datePermis" type="date"/>
        <s:fielderror fieldName="datePermis" cssClass="field-error"/>

        <label for="motDePasse">Mot de passe * (8 caractères minimum)</label>
        <s:password id="motDePasse" name="motDePasse" autocomplete="new-password"/>
        <s:fielderror fieldName="motDePasse" cssClass="field-error"/>

        <label for="confirmationMotDePasse">Confirmer le mot de passe *</label>
        <s:password id="confirmationMotDePasse" name="confirmationMotDePasse" autocomplete="new-password"/>
        <s:fielderror fieldName="confirmationMotDePasse" cssClass="field-error"/>

        <button type="submit" class="btn">Créer mon compte</button>
    </s:form>
    <p class="muted">Vous avez déjà un compte ? <a href="${ctx}/login">Se connecter</a></p>
</section>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

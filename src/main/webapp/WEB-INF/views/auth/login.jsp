<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<section class="card narrow">
    <h1>Connexion</h1>
    <s:form action="doLogin" namespace="/" method="post">
        <label for="email">E-mail</label>
        <s:textfield id="email" name="email" type="email"/>
        <s:fielderror fieldName="email" cssClass="field-error"/>

        <label for="motDePasse">Mot de passe</label>
        <s:password id="motDePasse" name="motDePasse"/>
        <s:fielderror fieldName="motDePasse" cssClass="field-error"/>

        <button type="submit" class="btn">Se connecter</button>
    </s:form>
    <p class="muted">Pas encore de compte ? <a href="${ctx}/inscription">Créer un compte client</a></p>
</section>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

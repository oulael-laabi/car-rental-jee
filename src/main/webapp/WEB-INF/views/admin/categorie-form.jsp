<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<h1><c:out value="${empty id ? 'Nouvelle catégorie' : 'Modifier la catégorie'}"/></h1>
<section class="card narrow">
    <s:form action="categorieSave" namespace="/admin" method="post">
        <s:hidden name="id"/>
        <label for="libelle">Libellé</label>
        <s:textfield id="libelle" name="libelle" maxlength="80"/>
        <s:fielderror fieldName="libelle" cssClass="field-error"/>
        <button type="submit" class="btn">Enregistrer</button>
        <a href="${ctx}/admin/categories">Annuler</a>
    </s:form>
</section>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

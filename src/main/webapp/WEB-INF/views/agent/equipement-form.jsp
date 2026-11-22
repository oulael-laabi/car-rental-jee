<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<h1><c:out value="${empty id ? 'Nouvel équipement' : 'Modifier un équipement'}"/></h1>
<section class="card narrow">
    <s:form action="equipementSave" namespace="/agent" method="post">
        <s:hidden name="id"/>
        <label for="libelle">Équipement</label>
        <s:textfield id="libelle" name="libelle" maxlength="100"/>
        <s:fielderror fieldName="libelle" cssClass="field-error"/>

        <label for="prixJournalier">Prix par jour (MAD)</label>
        <s:textfield id="prixJournalier" name="prixJournalier" type="number" min="0" step="0.01"/>
        <s:fielderror fieldName="prixJournalier" cssClass="field-error"/>

        <button type="submit" class="btn">Enregistrer</button>
        <a href="${ctx}/agent/equipements">Annuler</a>
    </s:form>
</section>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

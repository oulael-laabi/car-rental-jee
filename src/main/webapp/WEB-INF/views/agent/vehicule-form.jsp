<%@ include file="/WEB-INF/views/commun/header.jspf" %>
<h1><c:out value="${empty id ? 'Nouveau véhicule' : 'Modifier le véhicule'}"/></h1>

<c:if test="${empty categories}">
    <div class="alert alert-error">
        Aucune catégorie n'existe encore : demandez à l'administrateur d'en créer une (menu « Catégories »).
    </div>
</c:if>

<section class="card wide">
    <s:form action="vehiculeSave" namespace="/agent" method="post" enctype="multipart/form-data">
        <s:hidden name="id"/>

        <div class="grid2">
            <div>
                <label for="marque">Marque</label>
                <s:textfield id="marque" name="marque" maxlength="60"/>
                <s:fielderror fieldName="marque" cssClass="field-error"/>
            </div>
            <div>
                <label for="modele">Modèle</label>
                <s:textfield id="modele" name="modele" maxlength="60"/>
                <s:fielderror fieldName="modele" cssClass="field-error"/>
            </div>

            <div>
                <label for="immatriculation">Immatriculation</label>
                <s:textfield id="immatriculation" name="immatriculation" maxlength="20"/>
                <s:fielderror fieldName="immatriculation" cssClass="field-error"/>
            </div>
            <div>
                <label for="categorieId">Catégorie</label>
                <s:select id="categorieId" name="categorieId" list="categories" listKey="id" listValue="libelle"
                          headerKey="" headerValue="-- Choisir --"/>
                <s:fielderror fieldName="categorieId" cssClass="field-error"/>
            </div>

            <div>
                <label for="carburant">Carburant</label>
                <s:select id="carburant" name="carburant" list="carburants"
                          headerKey="" headerValue="-- Choisir --"/>
                <s:fielderror fieldName="carburant" cssClass="field-error"/>
            </div>
            <div>
                <label for="boite">Boîte de vitesses</label>
                <s:select id="boite" name="boite" list="boites"
                          headerKey="" headerValue="-- Choisir --"/>
                <s:fielderror fieldName="boite" cssClass="field-error"/>
            </div>

            <div>
                <label for="nbPlaces">Nombre de places</label>
                <s:textfield id="nbPlaces" name="nbPlaces" type="number" min="1" max="9"/>
                <s:fielderror fieldName="nbPlaces" cssClass="field-error"/>
            </div>
            <div>
                <label for="tarifJournalier">Tarif par jour (MAD)</label>
                <s:textfield id="tarifJournalier" name="tarifJournalier" type="number" min="0" step="0.01"/>
                <s:fielderror fieldName="tarifJournalier" cssClass="field-error"/>
            </div>

            <div>
                <label for="kilometrage">Kilométrage actuel</label>
                <s:textfield id="kilometrage" name="kilometrage" type="number" min="0"/>
                <s:fielderror fieldName="kilometrage" cssClass="field-error"/>
            </div>
            <div>
                <label for="photo">Photo (JPG ou PNG, 2 Mo maximum)</label>
                <c:if test="${not empty photoActuelle}">
                    <img class="thumb thumb-form" src="${ctx}/vehiculePhoto?id=${id}" alt="Photo actuelle">
                    <p class="muted">Photo actuelle : choisissez un fichier seulement pour la remplacer.</p>
                </c:if>
                <s:file id="photo" name="photo" accept="image/png,image/jpeg"/>
                <s:fielderror fieldName="photo" cssClass="field-error"/>
            </div>
        </div>

        <button type="submit" class="btn">Enregistrer</button>
        <a href="${ctx}/agent/vehicules">Annuler</a>
    </s:form>
</section>
<%@ include file="/WEB-INF/views/commun/footer.jspf" %>

<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Formulaire d'ajout / modification d'un produit. Attribut reçu : "produit" (bean ; id = 0 pour un ajout). --%>
<jsp:useBean id="produit" class="model.Produit" scope="request"/>
<%
    boolean edition = produit.getIdProduit() > 0;
    request.setAttribute("titre", edition ? "Modifier le produit" : "Nouveau produit");
%>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<h1><%= edition ? "Modifier le produit" : "Nouveau produit" %></h1>

<form method="post" action="<%= ctx %>/produits" class="formulaire">
    <input type="hidden" name="action" value="<%= edition ? "modifier" : "creer" %>">
<% if (edition) { %>
    <input type="hidden" name="id" value="<jsp:getProperty name="produit" property="idProduit"/>">
<% } %>
    <div class="champ">
        <label for="reference">Référence *</label>
        <input type="text" id="reference" name="reference" maxlength="50" required value="<%= HtmlUtil.esc(produit.getReference()) %>">
    </div>
    <div class="champ">
        <label for="designation">Désignation *</label>
        <input type="text" id="designation" name="designation" maxlength="200" required value="<%= HtmlUtil.esc(produit.getDesignation()) %>">
    </div>
    <div class="champ">
        <label for="prixHt">Prix unitaire HT (DT) *</label>
        <input type="text" id="prixHt" name="prixHt" inputmode="decimal" required value="<%= HtmlUtil.montant(produit.getPrixHt()) %>">
        <div class="aide">Le prix des commandes déjà saisies ne change pas (il est copié dans chaque ligne).</div>
    </div>
    <div class="champ">
        <label for="tauxTva">Taux de TVA (%) *</label>
        <input type="text" id="tauxTva" name="tauxTva" inputmode="decimal" required value="<%= produit.getTauxTva().stripTrailingZeros().toPlainString() %>">
        <div class="aide">Exemples : 19, 13, 7 ou 0.</div>
    </div>
    <div class="champ">
        <label for="quantiteStock">Quantité en stock *</label>
        <input type="number" id="quantiteStock" name="quantiteStock" min="0" step="1" required value="<jsp:getProperty name="produit" property="quantiteStock"/>">
    </div>
    <div class="actions">
        <button type="submit" class="btn btn-primary">Enregistrer</button>
        <a class="btn" href="<%= ctx %>/produits">Annuler</a>
    </div>
</form>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>

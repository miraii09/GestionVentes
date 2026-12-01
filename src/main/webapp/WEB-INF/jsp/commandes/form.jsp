<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.Client, model.LigneCommande, model.Produit" %>
<%-- Formulaire de création / modification d'une commande en brouillon. Attributs reçus : "commande", "clients", "produits", "nbLignes". --%>
<jsp:useBean id="commande" class="model.Commande" scope="request"/>
<jsp:useBean id="clients" type="java.util.List" scope="request"/>
<jsp:useBean id="produits" type="java.util.List" scope="request"/>
<%
    boolean edition = commande.getIdCommande() > 0;
    request.setAttribute("titre", edition ? "Modifier la commande" : "Nouvelle commande");
    int nbLignes = ((Integer) request.getAttribute("nbLignes")).intValue();
    String dateTexte = commande.getDateCommande() == null ? "" : commande.getDateCommande().toString();
%>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<h1><%= edition ? "Modifier la commande" : "Nouvelle commande" %></h1>

<form method="post" action="<%= ctx %>/commandes" class="formulaire">
    <input type="hidden" name="action" value="<%= edition ? "modifier" : "creer" %>">
<% if (edition) { %>
    <input type="hidden" name="id" value="<%= commande.getIdCommande() %>">
<% } %>
    <div class="champ">
        <label for="idClient">Client *</label>
        <select id="idClient" name="idClient" required>
            <option value="">-- Choisir un client --</option>
<% for (Object o : clients) {
       Client c = (Client) o; %>
            <option value="<%= c.getIdClient() %>" <%= c.getIdClient() == commande.getIdClient() ? "selected" : "" %>><%= HtmlUtil.esc(c.getRaisonSociale()) %></option>
<% } %>
        </select>
    </div>
    <div class="champ">
        <label for="dateCommande">Date de la commande</label>
        <input type="date" id="dateCommande" name="dateCommande" value="<%= dateTexte %>">
    </div>

    <h2>Lignes de la commande</h2>
    <div class="table-wrap">
    <table class="table">
        <thead><tr><th>N°</th><th>Produit</th><th>Quantité</th></tr></thead>
        <tbody>
<% for (int i = 0; i < nbLignes; i++) {
       LigneCommande l = i < commande.getLignes().size() ? commande.getLignes().get(i) : null;
       int idProduitChoisi = l == null ? 0 : l.getIdProduit();
       String quantiteTexte = l == null ? "" : String.valueOf(l.getQuantite()); %>
            <tr>
                <td><%= i + 1 %></td>
                <td>
                    <select name="idProduit">
                        <option value="0">-- Aucun --</option>
<%     for (Object o : produits) {
           Produit p = (Produit) o; %>
                        <option value="<%= p.getIdProduit() %>" <%= p.getIdProduit() == idProduitChoisi ? "selected" : "" %>><%= HtmlUtil.esc(p.getReference()) %> - <%= HtmlUtil.esc(p.getDesignation()) %> (<%= HtmlUtil.montant(p.getPrixHt()) %> HT, stock <%= p.getQuantiteStock() %>)</option>
<%     } %>
                    </select>
                </td>
                <td><input type="number" name="quantite" step="1" value="<%= quantiteTexte %>"></td>
            </tr>
<% } %>
        </tbody>
    </table>
    </div>
    <div class="aide">Laissez « Aucun » pour les lignes inutilisées. Le prix et la TVA sont repris du produit à l'enregistrement.</div>
    <div class="actions">
        <button type="submit" class="btn btn-primary">Enregistrer</button>
        <a class="btn" href="<%= ctx %>/commandes">Annuler</a>
    </div>
</form>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>

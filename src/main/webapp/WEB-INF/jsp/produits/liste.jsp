<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.Produit" %>
<%-- Liste, recherche, disponibilité et stock. Attributs reçus de ProduitServlet : "liste", "q", "inactifs". --%>
<jsp:useBean id="liste" type="java.util.List" scope="request"/>
<% request.setAttribute("titre", "Produits"); %>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<%
    String q = (String) request.getAttribute("q");
    boolean inactifs = Boolean.TRUE.equals(request.getAttribute("inactifs"));
    boolean peutEcrire = AuthFilter.peutEcrire(utilConnecte, "produits");
%>
<div class="page-head">
    <h1>Produits</h1>
    <% if (peutEcrire) { %><a class="btn btn-primary" href="<%= ctx %>/produits?action=nouveau">Nouveau produit</a><% } %>
</div>

<form method="get" action="<%= ctx %>/produits" class="filtres">
    <input type="hidden" name="action" value="liste">
    <input type="text" name="q" value="<%= HtmlUtil.esc(q) %>" placeholder="Rechercher par référence ou désignation">
    <label><input type="checkbox" name="inactifs" value="1" <%= inactifs ? "checked" : "" %>> Inclure les produits désactivés</label>
    <button type="submit" class="btn">Rechercher</button>
</form>

<div class="table-wrap">
<table class="table">
    <thead>
        <tr><th>Référence</th><th>Désignation</th><th class="num">Prix HT</th><th class="num">TVA (%)</th><th class="num">Stock</th><th>Disponibilité</th><th>État</th><th></th></tr>
    </thead>
    <tbody>
<% if (liste.isEmpty()) { %>
        <tr><td colspan="8" class="vide">Aucun produit trouvé.</td></tr>
<% } %>
<% for (Object o : liste) {
       Produit p = (Produit) o; %>
        <tr>
            <td><%= HtmlUtil.esc(p.getReference()) %></td>
            <td><%= HtmlUtil.esc(p.getDesignation()) %></td>
            <td class="num"><%= HtmlUtil.montant(p.getPrixHt()) %></td>
            <td class="num"><%= p.getTauxTva().stripTrailingZeros().toPlainString() %></td>
            <td class="num"><%= p.getQuantiteStock() %></td>
            <td><%= p.getQuantiteStock() > 0 ? "<span class=\"badge badge-ok\">Disponible</span>" : "<span class=\"badge badge-ko\">Rupture</span>" %></td>
            <td><%= p.isActif() ? "<span class=\"badge badge-ok\">Actif</span>" : "<span class=\"badge badge-ko\">Désactivé</span>" %></td>
            <td>
<% if (peutEcrire) { %>
                <a class="btn btn-small" href="<%= ctx %>/produits?action=modifier&amp;id=<%= p.getIdProduit() %>">Modifier</a>
                <form class="inline" method="post" action="<%= ctx %>/produits">
                    <input type="hidden" name="action" value="<%= p.isActif() ? "desactiver" : "reactiver" %>">
                    <input type="hidden" name="id" value="<%= p.getIdProduit() %>">
                    <button type="submit" class="btn btn-small"><%= p.isActif() ? "Désactiver" : "Réactiver" %></button>
                </form>
<% } %>
            </td>
        </tr>
<% } %>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>

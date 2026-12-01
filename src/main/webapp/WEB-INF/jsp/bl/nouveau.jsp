<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.LigneBL" %>
<% request.setAttribute("titre", "Nouveau bon de livraison"); %>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<jsp:useBean id="bl" class="model.BonLivraison" scope="request" />
<h1>Nouveau bon de livraison</h1>
<p>Commande <strong><jsp:getProperty name="bl" property="numeroCommande" /></strong>
   &middot; Client : <%= HtmlUtil.esc(bl.getClientNom()) %>
   &middot; Statut : <jsp:getProperty name="bl" property="statutCommande" /></p>

<form method="post" action="<%= ctx %>/bl">
  <input type="hidden" name="action" value="creer">
  <input type="hidden" name="idCommande" value="<%= bl.getIdCommande() %>">
  <table class="table" style="width:100%">
    <thead><tr><th>Référence</th><th>Désignation</th><th>Commandé</th><th>Déjà livré</th><th>Reste à livrer</th><th>Stock</th><th>Quantité à livrer</th></tr></thead>
    <tbody>
    <% for (LigneBL l : bl.getLignes()) { %>
      <tr>
        <td><%= HtmlUtil.esc(l.getReference()) %></td>
        <td><%= HtmlUtil.esc(l.getDesignation()) %></td>
        <td><%= l.getQuantiteCommandee() %></td>
        <td><%= l.getDejaLivre() %></td>
        <td><%= l.getResteALivrer() %></td>
        <td><%= l.getStock() %></td>
        <td><input type="number" name="qte_<%= l.getIdLigneCommande() %>" value="0" min="0"
                   <%= l.getResteALivrer() == 0 ? "disabled" : "" %>></td>
      </tr>
    <% } %>
    </tbody>
  </table>
  <p><button type="submit" class="btn btn-primary">Établir le BL</button>
     <a href="<%= ctx %>/commandes?action=detail&id=<%= bl.getIdCommande() %>">Retour à la commande</a></p>
</form>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>
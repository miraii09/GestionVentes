<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.LigneBL" %>
<% request.setAttribute("titre", "Bon de livraison"); %>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<jsp:useBean id="bl" class="model.BonLivraison" scope="request" />
<h1>BL <jsp:getProperty name="bl" property="numero" /> (<jsp:getProperty name="bl" property="statut" />)</h1>
<p>Date : <%= bl.getDateBl() %><br>
   Client : <%= HtmlUtil.esc(bl.getClientNom()) %><br>
   Commande : <a href="<%= ctx %>/commandes?action=detail&id=<%= bl.getIdCommande() %>"><jsp:getProperty name="bl" property="numeroCommande" /></a></p>
<table class="table" style="width:100%">
  <thead><tr><th>Référence</th><th>Désignation</th><th>Qté commandée</th><th>Qté livrée</th></tr></thead>
  <tbody>
  <% for (LigneBL l : bl.getLignes()) { %>
    <tr><td><%= HtmlUtil.esc(l.getReference()) %></td><td><%= HtmlUtil.esc(l.getDesignation()) %></td>
        <td><%= l.getQuantiteCommandee() %></td><td><%= l.getQuantiteLivree() %></td></tr>
  <% } %>
  </tbody>
</table>
<p>
  <a href="<%= ctx %>/bl">Retour à la liste</a>
</p>
<% if ("ETABLI".equals(bl.getStatut()) && AuthFilter.peutEcrire(utilConnecte, "bl")) { %>
<form method="post" action="<%= ctx %>/bl" onsubmit="return confirm('Annuler ce bon de livraison ?');">
  <input type="hidden" name="action" value="annuler">
  <input type="hidden" name="id" value="<%= bl.getId() %>">
  <button type="submit" class="btn">Annuler le BL</button>
</form>
<% } %>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.BonLivraison" %>
<% request.setAttribute("titre", "Bons de livraison"); %>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<%
    List<BonLivraison> liste = (List<BonLivraison>) request.getAttribute("liste");
%>
<h1>Bons de livraison</h1>
<table class="table" style="width:100%">
  <thead><tr><th>Numéro</th><th>Date</th><th>Commande</th><th>Client</th><th>Statut</th><th></th></tr></thead>
  <tbody>
  <% if (liste != null) for (BonLivraison b : liste) { %>
    <tr>
      <td><%= HtmlUtil.esc(b.getNumero()) %></td>
      <td><%= b.getDateBl() %></td>
      <td><%= HtmlUtil.esc(b.getNumeroCommande()) %></td>
      <td><%= HtmlUtil.esc(b.getClientNom()) %></td>
      <td><%= b.getStatut() %></td>
      <td><a href="<%= ctx %>/bl?action=detail&id=<%= b.getId() %>">Détail</a></td>
    </tr>
  <% } %>
  </tbody>
</table>
<% if (liste == null || liste.isEmpty()) { %><p>Aucun bon de livraison.</p><% } %>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>
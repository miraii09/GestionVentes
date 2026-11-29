<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.Client" %>
<%-- Liste et recherche des clients. Attributs reçus de ClientServlet : "liste", "q", "inactifs". --%>
<jsp:useBean id="liste" type="java.util.List" scope="request"/>
<% request.setAttribute("titre", "Clients"); %>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<%
    String q = (String) request.getAttribute("q");
    boolean inactifs = Boolean.TRUE.equals(request.getAttribute("inactifs"));
    boolean peutEcrire = AuthFilter.peutEcrire(utilConnecte, "clients");
%>
<div class="page-head">
    <h1>Clients</h1>
    <% if (peutEcrire) { %><a class="btn btn-primary" href="<%= ctx %>/clients?action=nouveau">Nouveau client</a><% } %>
</div>

<form method="get" action="<%= ctx %>/clients" class="filtres">
    <input type="hidden" name="action" value="liste">
    <input type="text" name="q" value="<%= HtmlUtil.esc(q) %>" placeholder="Rechercher (nom, téléphone, email, identifiant fiscal)">
    <label><input type="checkbox" name="inactifs" value="1" <%= inactifs ? "checked" : "" %>> Inclure les clients désactivés</label>
    <button type="submit" class="btn">Rechercher</button>
</form>

<div class="table-wrap">
<table class="table">
    <thead>
        <tr><th>Raison sociale</th><th>Téléphone</th><th>Email</th><th>Identifiant fiscal</th><th>État</th><th></th></tr>
    </thead>
    <tbody>
<% if (liste.isEmpty()) { %>
        <tr><td colspan="6" class="vide">Aucun client trouvé.</td></tr>
<% } %>
<% for (Object o : liste) {
       Client c = (Client) o; %>
        <tr>
            <td><a href="<%= ctx %>/clients?action=detail&amp;id=<%= c.getIdClient() %>"><%= HtmlUtil.esc(c.getRaisonSociale()) %></a></td>
            <td><%= HtmlUtil.esc(c.getTelephone()) %></td>
            <td><%= HtmlUtil.esc(c.getEmail()) %></td>
            <td><%= HtmlUtil.esc(c.getIdentifiantFiscal()) %></td>
            <td><%= c.isActif() ? "<span class=\"badge badge-ok\">Actif</span>" : "<span class=\"badge badge-ko\">Désactivé</span>" %></td>
            <td>
                <a class="btn btn-small" href="<%= ctx %>/clients?action=detail&amp;id=<%= c.getIdClient() %>">Détail</a>
                <% if (peutEcrire) { %><a class="btn btn-small" href="<%= ctx %>/clients?action=modifier&amp;id=<%= c.getIdClient() %>">Modifier</a><% } %>
            </td>
        </tr>
<% } %>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>

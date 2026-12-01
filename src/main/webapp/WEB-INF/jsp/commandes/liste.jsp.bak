<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.Client, model.Commande" %>
<%-- Liste et recherche des commandes. Attributs reçus de CommandeServlet : "liste", "clients", "filtreClient", "filtreDu", "filtreAu", "filtreStatut". --%>
<jsp:useBean id="liste" type="java.util.List" scope="request"/>
<jsp:useBean id="clients" type="java.util.List" scope="request"/>
<%!
    /** Classe CSS du badge de statut (affichage uniquement). */
    static String classeStatut(String statut) {
        if ("ANNULEE".equals(statut)) {
            return "badge badge-ko";
        }
        if ("LIVREE".equals(statut) || "VALIDEE".equals(statut)) {
            return "badge badge-ok";
        }
        if ("PARTIELLEMENT_LIVREE".equals(statut)) {
            return "badge badge-avert";
        }
        return "badge";
    }
%>
<% request.setAttribute("titre", "Commandes"); %>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<%
    int filtreClient = ((Integer) request.getAttribute("filtreClient")).intValue();
    String filtreDu = (String) request.getAttribute("filtreDu");
    String filtreAu = (String) request.getAttribute("filtreAu");
    String filtreStatut = (String) request.getAttribute("filtreStatut");
    boolean peutEcrire = AuthFilter.peutEcrire(utilConnecte, "commandes");
    String[] statuts = {"BROUILLON", "VALIDEE", "PARTIELLEMENT_LIVREE", "LIVREE", "ANNULEE"};
%>
<div class="page-head">
    <h1>Commandes</h1>
    <% if (peutEcrire) { %><a class="btn btn-primary" href="<%= ctx %>/commandes?action=nouveau">Nouvelle commande</a><% } %>
</div>

<form method="get" action="<%= ctx %>/commandes" class="filtres">
    <input type="hidden" name="action" value="liste">
    <select name="client">
        <option value="0">Tous les clients</option>
<% for (Object o : clients) {
       Client c = (Client) o; %>
        <option value="<%= c.getIdClient() %>" <%= c.getIdClient() == filtreClient ? "selected" : "" %>><%= HtmlUtil.esc(c.getRaisonSociale()) %></option>
<% } %>
    </select>
    <label>Du <input type="date" name="du" value="<%= HtmlUtil.esc(filtreDu) %>"></label>
    <label>Au <input type="date" name="au" value="<%= HtmlUtil.esc(filtreAu) %>"></label>
    <select name="statut">
        <option value="">Tous les statuts</option>
<% for (String s : statuts) { %>
        <option value="<%= s %>" <%= s.equals(filtreStatut) ? "selected" : "" %>><%= s %></option>
<% } %>
    </select>
    <button type="submit" class="btn">Rechercher</button>
</form>

<div class="table-wrap">
<table class="table">
    <thead>
        <tr><th>Numéro</th><th>Date</th><th>Client</th><th>Statut</th><th class="num">Montant HT</th><th class="num">TVA</th><th class="num">Montant TTC</th><th></th></tr>
    </thead>
    <tbody>
<% if (liste.isEmpty()) { %>
        <tr><td colspan="8" class="vide">Aucune commande trouvée.</td></tr>
<% } %>
<% for (Object o : liste) {
       Commande c = (Commande) o; %>
        <tr>
            <td><a href="<%= ctx %>/commandes?action=detail&amp;id=<%= c.getIdCommande() %>"><%= HtmlUtil.esc(c.getNumero()) %></a></td>
            <td><%= c.getDateCommande() %></td><td><%= c.getDateCommande() %></td>
            <td><%= HtmlUtil.esc(c.getClientRaisonSociale()) %></td>
            <td><span class="<%= classeStatut(c.getStatut()) %>"><%= HtmlUtil.esc(c.getStatut()) %></span></td>
            <td class="num"><%= HtmlUtil.montant(c.getMontantHt()) %></td>
            <td class="num"><%= HtmlUtil.montant(c.getMontantTva()) %></td>
            <td class="num"><%= HtmlUtil.montant(c.getMontantTtc()) %></td>
            <td><a class="btn btn-small" href="<%= ctx %>/commandes?action=detail&amp;id=<%= c.getIdCommande() %>">Détail</a></td>
        </tr>
<% } %>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>

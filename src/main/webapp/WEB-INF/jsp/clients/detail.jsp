<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.Client, model.Commande, model.Facture" %>
<%-- Fiche client + historique. Attributs reçus : "client", "commandes", "factures". --%>
<jsp:useBean id="client" class="model.Client" scope="request"/>
<jsp:useBean id="commandes" type="java.util.List" scope="request"/>
<jsp:useBean id="factures" type="java.util.List" scope="request"/>
<% request.setAttribute("titre", "Client"); %>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<%
    boolean peutEcrire = AuthFilter.peutEcrire(utilConnecte, "clients");
%>
<div class="page-head">
    <h1><%= HtmlUtil.esc(client.getRaisonSociale()) %>
        <%= client.isActif() ? "<span class=\"badge badge-ok\">Actif</span>" : "<span class=\"badge badge-ko\">Désactivé</span>" %></h1>
    <a class="btn" href="<%= ctx %>/clients">Retour à la liste</a>
</div>

<div class="carte">
    <dl class="fiche">
        <dt>Numéro client</dt><dd><jsp:getProperty name="client" property="idClient"/></dd>
        <dt>Adresse</dt><dd><%= HtmlUtil.esc(client.getAdresse()) %></dd>
        <dt>Téléphone</dt><dd><%= HtmlUtil.esc(client.getTelephone()) %></dd>
        <dt>Email</dt><dd><%= HtmlUtil.esc(client.getEmail()) %></dd>
        <dt>Identifiant fiscal</dt><dd><%= HtmlUtil.esc(client.getIdentifiantFiscal()) %></dd>
    </dl>
<% if (peutEcrire) { %>
    <div class="actions">
        <a class="btn" href="<%= ctx %>/clients?action=modifier&amp;id=<%= client.getIdClient() %>">Modifier</a>
<%     if (client.isActif()) { %>
        <form class="inline" method="post" action="<%= ctx %>/clients" onsubmit="return confirm('Désactiver ce client ?');">
            <input type="hidden" name="action" value="desactiver"><input type="hidden" name="id" value="<%= client.getIdClient() %>">
            <button type="submit" class="btn">Désactiver</button>
        </form>
<%     } else { %>
        <form class="inline" method="post" action="<%= ctx %>/clients">
            <input type="hidden" name="action" value="reactiver"><input type="hidden" name="id" value="<%= client.getIdClient() %>">
            <button type="submit" class="btn">Réactiver</button>
        </form>
<%     } %>
        <form class="inline" method="post" action="<%= ctx %>/clients" onsubmit="return confirm('Supprimer définitivement ce client ?');">
            <input type="hidden" name="action" value="supprimer"><input type="hidden" name="id" value="<%= client.getIdClient() %>">
            <button type="submit" class="btn btn-danger">Supprimer</button>
        </form>
    </div>
    <div class="aide" style="margin-top:8px;color:#5b6770;font-size:12px;">La suppression n'est possible que si le client n'a aucune commande ni facture.</div>
<% } %>
</div>

<h2>Historique des commandes</h2>
<div class="table-wrap">
<table class="table">
    <thead><tr><th>Numéro</th><th>Date</th><th>Statut</th><th class="num">Montant HT</th><th class="num">TVA</th><th class="num">Montant TTC</th></tr></thead>
    <tbody>
<% if (commandes.isEmpty()) { %>
        <tr><td colspan="6" class="vide">Aucune commande.</td></tr>
<% } %>
<% for (Object o : commandes) {
       Commande c = (Commande) o; %>
        <tr>
            <td><a href="<%= ctx %>/commandes?action=detail&amp;id=<%= c.getIdCommande() %>"><%= HtmlUtil.esc(c.getNumero()) %></a></td>
            <td><%= c.getDateCommande() %></td>
            <td><span class="badge"><%= HtmlUtil.esc(c.getStatut()) %></span></td>
            <td class="num"><%= HtmlUtil.montant(c.getMontantHt()) %></td>
            <td class="num"><%= HtmlUtil.montant(c.getMontantTva()) %></td>
            <td class="num"><%= HtmlUtil.montant(c.getMontantTtc()) %></td>
        </tr>
<% } %>
    </tbody>
</table>
</div>

<h2>Historique des factures</h2>
<div class="table-wrap">
<table class="table">
    <thead><tr><th>Numéro</th><th>Date</th><th>Statut</th><th class="num">Montant TTC</th><th class="num">Réglé</th><th class="num">Reste à payer</th></tr></thead>
    <tbody>
<% if (factures.isEmpty()) { %>
        <tr><td colspan="6" class="vide">Aucune facture.</td></tr>
<% } %>
<% for (Object o : factures) {
       Facture f = (Facture) o; %>
        <tr>
            <td><a href="<%= ctx %>/factures?action=detail&amp;id=<%= f.getIdFacture() %>"><%= HtmlUtil.esc(f.getNumero()) %></a></td>
            <td><%= f.getDateFacture() %></td>
            <td><span class="badge"><%= HtmlUtil.esc(f.getStatut()) %></span></td>
            <td class="num"><%= HtmlUtil.montant(f.getMontantTtc()) %></td>
            <td class="num"><%= HtmlUtil.montant(f.getMontantRegle()) %></td>
            <td class="num"><%= HtmlUtil.montant(f.getResteAPayer()) %></td>
        </tr>
<% } %>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>

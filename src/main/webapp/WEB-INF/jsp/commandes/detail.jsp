<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.Commande, model.LigneCommande" %>
<%-- Détail d'une commande : lignes, montants, statut et actions. Attribut reçu : "commande". --%>
<jsp:useBean id="commande" class="model.Commande" scope="request"/>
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
<% request.setAttribute("titre", "Commande"); %>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<%
    boolean peutEcrire = AuthFilter.peutEcrire(utilConnecte, "commandes");
    boolean peutLivrer = AuthFilter.peutEcrire(utilConnecte, "bl");
    String statut = commande.getStatut();
    boolean brouillon = Commande.BROUILLON.equals(statut);
    boolean validee = Commande.VALIDEE.equals(statut);
    boolean aLivrer = validee || Commande.PARTIELLEMENT_LIVREE.equals(statut);
%>
<div class="page-head">
    <h1>Commande <%= HtmlUtil.esc(commande.getNumero()) %>
        <span class="<%= classeStatut(statut) %>"><%= HtmlUtil.esc(statut) %></span></h1>
    <a class="btn" href="<%= ctx %>/commandes">Retour à la liste</a>
</div>

<div class="carte">
    <dl class="fiche">
        <dt>Client</dt><dd><%= HtmlUtil.esc(commande.getClientRaisonSociale()) %></dd>
        <dt>Date</dt><dd><%= commande.getDateCommande() %></dd>
        <dt>Montant HT</dt><dd><%= HtmlUtil.montant(commande.getMontantHt()) %></dd>
        <dt>TVA</dt><dd><%= HtmlUtil.montant(commande.getMontantTva()) %></dd>
        <dt>Montant TTC</dt><dd><strong><%= HtmlUtil.montant(commande.getMontantTtc()) %></strong></dd>
    </dl>
<% if ((peutEcrire && (brouillon || validee)) || (peutLivrer && aLivrer)) { %>
    <div class="actions">
<%     if (peutEcrire && brouillon) { %>
        <a class="btn" href="<%= ctx %>/commandes?action=modifier&amp;id=<%= commande.getIdCommande() %>">Modifier</a>
        <form class="inline" method="post" action="<%= ctx %>/commandes">
            <input type="hidden" name="action" value="valider"><input type="hidden" name="id" value="<%= commande.getIdCommande() %>">
            <button type="submit" class="btn btn-primary">Valider la commande</button>
        </form>
<%     } %>
<%     if (peutLivrer && aLivrer) { %>
        <a class="btn btn-primary" href="<%= ctx %>/bl?action=nouveau&amp;idCommande=<%= commande.getIdCommande() %>">Créer un bon de livraison</a>
<%     } %>
<%     if (peutEcrire && (brouillon || validee)) { %>
        <form class="inline" method="post" action="<%= ctx %>/commandes" onsubmit="return confirm('Annuler cette commande ?');">
            <input type="hidden" name="action" value="annuler"><input type="hidden" name="id" value="<%= commande.getIdCommande() %>">
            <button type="submit" class="btn btn-danger">Annuler la commande</button>
        </form>
<%     } %>
    </div>
<% } %>
</div>

<h2>Lignes de la commande</h2>
<div class="table-wrap">
<table class="table">
    <thead>
        <tr><th>Référence</th><th>Désignation</th><th class="num">Quantité</th><th class="num">Prix unitaire HT</th><th class="num">TVA %</th><th class="num">Livré</th><th class="num">Reste à livrer</th><th class="num">Montant HT</th><th class="num">Montant TTC</th></tr>
    </thead>
    <tbody>
<% if (commande.getLignes().isEmpty()) { %>
        <tr><td colspan="9" class="vide">Cette commande ne contient aucune ligne.</td></tr>
<% } %>
<% for (LigneCommande l : commande.getLignes()) { %>
        <tr>
            <td><%= HtmlUtil.esc(l.getProduitReference()) %></td>
            <td><%= HtmlUtil.esc(l.getProduitDesignation()) %></td>
            <td class="num"><%= l.getQuantite() %></td>
            <td class="num"><%= HtmlUtil.montant(l.getPrixUnitaireHt()) %></td>
            <td class="num"><%= HtmlUtil.montant(l.getTauxTva()) %></td>
            <td class="num"><%= l.getQuantiteLivree() %></td>
            <td class="num"><%= l.getResteALivrer() %></td>
            <td class="num"><%= HtmlUtil.montant(l.getMontantHt()) %></td>
            <td class="num"><%= HtmlUtil.montant(l.getMontantTtc()) %></td>
        </tr>
<% } %>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>

<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%--
  Page d'accueil (protégée par AuthFilter) : raccourcis vers les modules autorisés pour le profil connecté.
--%>
<%
    request.setAttribute("titre", "Accueil");
%>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<%
    // Modules : { segment d'URL, libellé, description }
    String[][] modules = {
        {"dashboard", "Tableau de bord", "Indicateurs de vente et de règlement"},
        {"clients", "Clients", "Fichier clients et historique"},
        {"produits", "Produits", "Catalogue, prix et stock"},
        {"commandes", "Commandes", "Saisie et suivi des commandes"},
        {"bl", "Bons de livraison", "Livraisons totales ou partielles"},
        {"factures", "Factures", "Facturation des quantités livrées"},
        {"reglements", "Règlements", "Paiements et restes à payer"},
        {"utilisateurs", "Utilisateurs", "Comptes et rôles"}
    };
%>
<h1>Bienvenue<%= utilConnecte != null ? ", " + HtmlUtil.esc(utilConnecte.getPrenom()) : "" %></h1>
<%
    if (utilConnecte != null) {
        StringBuilder profils = new StringBuilder();
        for (String r : utilConnecte.getRoles()) {
            if (profils.length() > 0) {
                profils.append(", ");
            }
            profils.append(libelleRole(r));
        }
%>
<p>Profil : <strong><%= HtmlUtil.esc(profils.toString()) %></strong></p>
<% } %>
<div class="modules">
<% for (String[] m : modules) {
       if (AuthFilter.peutLire(utilConnecte, m[0])) { %>
    <a class="module" href="<%= ctx %>/<%= m[0] %>"><strong><%= m[1] %></strong><span><%= m[2] %></span></a>
<%     }
   } %>
</div>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>

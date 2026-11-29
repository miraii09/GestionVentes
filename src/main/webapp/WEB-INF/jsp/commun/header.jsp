<%--
  En-tête commun, inclus au début de chaque page protégée :
      <% request.setAttribute("titre", "Mon titre"); %>
      <%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
  Fournit aux pages qui l'incluent :
      ctx           = chemin de contexte de l'application (pour construire les liens)
      utilConnecte  = utilisateur connecté (bean Utilisateur de la session)
  Ainsi que les classes importées : Utilisateur, AuthFilter, HtmlUtil.
  Affiche automatiquement les messages : session "flash" / "flashErreur" (après une redirection)
  et attributs de requête "message" / "erreur".
  Ne pas redéclarer les variables ctx et utilConnecte dans les pages.
--%>
<%@ page import="model.Utilisateur, filter.AuthFilter, util.HtmlUtil" %>
<%!
    /** Libellé lisible d'un rôle (affichage uniquement). */
    static String libelleRole(String role) {
        if (Utilisateur.ROLE_ADMIN.equals(role)) return "Administrateur";
        if (Utilisateur.ROLE_COMMERCIAL.equals(role)) return "Commercial";
        if (Utilisateur.ROLE_MAGASINIER.equals(role)) return "Gestionnaire / magasinier";
        if (Utilisateur.ROLE_COMPTABLE.equals(role)) return "Comptable";
        return role;
    }
%>
<%
    String ctx = request.getContextPath();
    Utilisateur utilConnecte = (Utilisateur) session.getAttribute("utilisateur");
    String titrePage = (String) request.getAttribute("titre");
    if (titrePage == null) {
        titrePage = "Gestion des ventes";
    }
    String bandeauFlash = (String) session.getAttribute("flash");
    String bandeauFlashErreur = (String) session.getAttribute("flashErreur");
    session.removeAttribute("flash");
    session.removeAttribute("flashErreur");
    String bandeauMessage = (String) request.getAttribute("message");
    String bandeauErreur = (String) request.getAttribute("erreur");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%= HtmlUtil.esc(titrePage) %> - Gestion des ventes</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
<header class="topbar">
    <a class="marque" href="<%= ctx %>/index.jsp">Gestion des ventes</a>
    <nav>
<% if (utilConnecte != null) { %>
        <a href="<%= ctx %>/index.jsp">Accueil</a>
<%     if (AuthFilter.peutLire(utilConnecte, "dashboard")) { %><a href="<%= ctx %>/dashboard">Tableau de bord</a><% } %>
<%     if (AuthFilter.peutLire(utilConnecte, "clients")) { %><a href="<%= ctx %>/clients">Clients</a><% } %>
<%     if (AuthFilter.peutLire(utilConnecte, "produits")) { %><a href="<%= ctx %>/produits">Produits</a><% } %>
<%     if (AuthFilter.peutLire(utilConnecte, "commandes")) { %><a href="<%= ctx %>/commandes">Commandes</a><% } %>
<%     if (AuthFilter.peutLire(utilConnecte, "bl")) { %><a href="<%= ctx %>/bl">Bons de livraison</a><% } %>
<%     if (AuthFilter.peutLire(utilConnecte, "factures")) { %><a href="<%= ctx %>/factures">Factures</a><% } %>
<%     if (AuthFilter.peutLire(utilConnecte, "reglements")) { %><a href="<%= ctx %>/reglements">Règlements</a><% } %>
<%     if (AuthFilter.peutLire(utilConnecte, "utilisateurs")) { %><a href="<%= ctx %>/utilisateurs">Utilisateurs</a><% } %>
<% } %>
    </nav>
<% if (utilConnecte != null) { %>
    <div class="compte">
        <%= HtmlUtil.esc(utilConnecte.getNomComplet()) %>
        <a href="<%= ctx %>/logout">Déconnexion</a>
    </div>
<% } else { %>
    <div class="compte"><a href="<%= ctx %>/login">Connexion</a></div>
<% } %>
</header>
<main class="container">
<% if (bandeauFlash != null) { %><div class="alert alert-ok"><%= HtmlUtil.esc(bandeauFlash) %></div><% } %>
<% if (bandeauMessage != null) { %><div class="alert alert-ok"><%= HtmlUtil.esc(bandeauMessage) %></div><% } %>
<% if (bandeauFlashErreur != null) { %><div class="alert alert-ko"><%= HtmlUtil.esc(bandeauFlashErreur) %></div><% } %>
<% if (bandeauErreur != null) { %><div class="alert alert-ko"><%= HtmlUtil.esc(bandeauErreur) %></div><% } %>

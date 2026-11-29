<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.Utilisateur" %>
<%--
  Création / modification d'un compte. Attribut reçu : "compte" (bean Utilisateur ; id = 0 pour une création).
  Attention : l'attribut "utilisateur" est réservé à l'utilisateur CONNECTÉ (session).
--%>
<jsp:useBean id="compte" class="model.Utilisateur" scope="request"/>
<%
    boolean edition = compte.getIdUtilisateur() > 0;
    request.setAttribute("titre", edition ? "Modifier le compte" : "Nouveau compte");
%>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<h1><%= edition ? "Modifier le compte" : "Nouveau compte" %></h1>

<form method="post" action="<%= ctx %>/utilisateurs" class="formulaire">
    <input type="hidden" name="action" value="<%= edition ? "modifier" : "creer" %>">
<% if (edition) { %>
    <input type="hidden" name="id" value="<jsp:getProperty name="compte" property="idUtilisateur"/>">
<% } %>
    <div class="champ">
        <label for="prenom">Prénom *</label>
        <input type="text" id="prenom" name="prenom" maxlength="100" required value="<%= HtmlUtil.esc(compte.getPrenom()) %>">
    </div>
    <div class="champ">
        <label for="nom">Nom *</label>
        <input type="text" id="nom" name="nom" maxlength="100" required value="<%= HtmlUtil.esc(compte.getNom()) %>">
    </div>
    <div class="champ">
        <label for="email">Email (identifiant de connexion) *</label>
        <input type="email" id="email" name="email" maxlength="150" required value="<%= HtmlUtil.esc(compte.getEmail()) %>">
    </div>
<% if (!edition) { %>
    <div class="champ">
        <label for="motdepasse">Mot de passe initial *</label>
        <input type="password" id="motdepasse" name="motdepasse" minlength="8" required autocomplete="new-password">
        <div class="aide">8 caractères minimum.</div>
    </div>
<% } %>
    <div class="champ cases">
        <label>Rôles * (un compte peut cumuler plusieurs rôles)</label>
<% for (String r : Utilisateur.ROLES_VALIDES) { %>
        <label><input type="checkbox" name="roles" value="<%= r %>" <%= compte.hasRole(r) ? "checked" : "" %>><%= libelleRole(r) %></label>
<% } %>
    </div>
    <div class="actions">
        <button type="submit" class="btn btn-primary">Enregistrer</button>
        <a class="btn" href="<%= ctx %>/utilisateurs">Annuler</a>
    </div>
</form>

<% if (edition) { %>
<h2>Réinitialiser le mot de passe</h2>
<form method="post" action="<%= ctx %>/utilisateurs" class="formulaire">
    <input type="hidden" name="action" value="motdepasse">
    <input type="hidden" name="id" value="<%= compte.getIdUtilisateur() %>">
    <div class="champ">
        <label for="nouveau">Nouveau mot de passe</label>
        <input type="password" id="nouveau" name="nouveau" minlength="8" required autocomplete="new-password">
    </div>
    <div class="actions"><button type="submit" class="btn">Réinitialiser</button></div>
</form>
<% } %>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>

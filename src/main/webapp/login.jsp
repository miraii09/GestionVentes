<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="util.HtmlUtil" %>
<%--
  Page de connexion (publique). Le formulaire est envoyé en POST à LoginServlet (/login).
  Attributs de requête possibles : "erreur" (message d'échec), "email" (valeur à réafficher).
--%>
<%
    String ctx = request.getContextPath();
    String erreur = (String) request.getAttribute("erreur");
    String email = (String) request.getAttribute("email");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Connexion - Gestion des ventes</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
<div class="login-page">
    <div class="login-box">
        <h1>Gestion des ventes</h1>
        <% if (erreur != null) { %><div class="alert alert-ko"><%= HtmlUtil.esc(erreur) %></div><% } %>
        <form method="post" action="<%= ctx %>/login">
            <div class="champ">
                <label for="email">Adresse email</label>
                <input type="email" id="email" name="email" value="<%= HtmlUtil.esc(email) %>" required autofocus>
            </div>
            <div class="champ">
                <label for="motdepasse">Mot de passe</label>
                <input type="password" id="motdepasse" name="motdepasse" required>
            </div>
            <button type="submit" class="btn btn-primary">Se connecter</button>
        </form>
    </div>
</div>
</body>
</html>

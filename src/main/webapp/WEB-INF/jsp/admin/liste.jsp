<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.Utilisateur" %>
<%-- Liste des comptes (ADMIN). Attribut reçu de UtilisateurServlet : "liste". --%>
<jsp:useBean id="liste" type="java.util.List" scope="request"/>
<% request.setAttribute("titre", "Utilisateurs"); %>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<div class="page-head">
    <h1>Utilisateurs et rôles</h1>
    <a class="btn btn-primary" href="<%= ctx %>/utilisateurs?action=nouveau">Nouveau compte</a>
</div>

<div class="table-wrap">
<table class="table">
    <thead><tr><th>Nom</th><th>Email</th><th>Rôles</th><th>État</th><th></th></tr></thead>
    <tbody>
<% if (liste.isEmpty()) { %>
        <tr><td colspan="5" class="vide">Aucun utilisateur.</td></tr>
<% } %>
<% for (Object o : liste) {
       Utilisateur u = (Utilisateur) o;
       StringBuilder roles = new StringBuilder();
       for (String r : u.getRoles()) {
           if (roles.length() > 0) { roles.append(", "); }
           roles.append(libelleRole(r));
       }
       boolean moi = utilConnecte != null && utilConnecte.getIdUtilisateur() == u.getIdUtilisateur(); %>
        <tr>
            <td><%= HtmlUtil.esc(u.getNomComplet()) %><%= moi ? " <span class=\"badge\">vous</span>" : "" %></td>
            <td><%= HtmlUtil.esc(u.getEmail()) %></td>
            <td><%= HtmlUtil.esc(roles.toString()) %></td>
            <td><%= u.isActif() ? "<span class=\"badge badge-ok\">Actif</span>" : "<span class=\"badge badge-ko\">Désactivé</span>" %></td>
            <td>
                <a class="btn btn-small" href="<%= ctx %>/utilisateurs?action=modifier&amp;id=<%= u.getIdUtilisateur() %>">Modifier</a>
                <form class="inline" method="post" action="<%= ctx %>/utilisateurs">
                    <input type="hidden" name="action" value="<%= u.isActif() ? "desactiver" : "activer" %>">
                    <input type="hidden" name="id" value="<%= u.getIdUtilisateur() %>">
                    <button type="submit" class="btn btn-small"><%= u.isActif() ? "Désactiver" : "Activer" %></button>
                </form>
            </td>
        </tr>
<% } %>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>

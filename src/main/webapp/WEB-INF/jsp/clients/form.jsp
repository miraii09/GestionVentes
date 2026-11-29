<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Formulaire d'ajout / modification d'un client. Attribut reçu : "client" (bean ; id = 0 pour un ajout). --%>
<jsp:useBean id="client" class="model.Client" scope="request"/>
<%
    boolean edition = client.getIdClient() > 0;
    request.setAttribute("titre", edition ? "Modifier le client" : "Nouveau client");
%>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<h1><%= edition ? "Modifier le client" : "Nouveau client" %></h1>

<form method="post" action="<%= ctx %>/clients" class="formulaire">
    <input type="hidden" name="action" value="<%= edition ? "modifier" : "creer" %>">
<% if (edition) { %>
    <input type="hidden" name="id" value="<jsp:getProperty name="client" property="idClient"/>">
<% } %>
    <div class="champ">
        <label for="raisonSociale">Raison sociale ou nom *</label>
        <input type="text" id="raisonSociale" name="raisonSociale" maxlength="150" required value="<%= HtmlUtil.esc(client.getRaisonSociale()) %>">
    </div>
    <div class="champ">
        <label for="adresse">Adresse</label>
        <input type="text" id="adresse" name="adresse" maxlength="255" value="<%= HtmlUtil.esc(client.getAdresse()) %>">
    </div>
    <div class="champ">
        <label for="telephone">Téléphone</label>
        <input type="text" id="telephone" name="telephone" maxlength="30" value="<%= HtmlUtil.esc(client.getTelephone()) %>">
    </div>
    <div class="champ">
        <label for="email">Email</label>
        <input type="email" id="email" name="email" maxlength="150" value="<%= HtmlUtil.esc(client.getEmail()) %>">
    </div>
    <div class="champ">
        <label for="identifiantFiscal">Identifiant fiscal</label>
        <input type="text" id="identifiantFiscal" name="identifiantFiscal" maxlength="50" value="<%= HtmlUtil.esc(client.getIdentifiantFiscal()) %>">
        <div class="aide">Facultatif (client professionnel).</div>
    </div>
    <div class="actions">
        <button type="submit" class="btn btn-primary">Enregistrer</button>
        <a class="btn" href="<%= ctx %>/clients">Annuler</a>
    </div>
</form>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>

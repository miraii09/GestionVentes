<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%--
  Page d'erreur commune : utilisée par le filtre (403), par web.xml (403, 404, 500, exceptions)
  et utilisable via forward avec l'attribut de requête "erreur".
--%>
<%
    int statutHttp = response.getStatus();
    String titreErreur;
    String texteErreur;
    if (statutHttp == 403) {
        titreErreur = "Accès refusé";
        texteErreur = "Vous n'avez pas les droits nécessaires pour cette opération.";
    } else if (statutHttp == 404) {
        titreErreur = "Page introuvable";
        texteErreur = "L'adresse demandée n'existe pas.";
    } else if (statutHttp >= 500) {
        titreErreur = "Erreur interne";
        texteErreur = "Une erreur inattendue s'est produite. Réessayez ou contactez un administrateur.";
    } else {
        titreErreur = "Erreur";
        texteErreur = "L'opération n'a pas pu être effectuée.";
    }
    request.setAttribute("titre", titreErreur);
%>
<%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
<h1><%= HtmlUtil.esc(titreErreur) %></h1>
<p><%= HtmlUtil.esc(texteErreur) %></p>
<p><a class="btn" href="<%= ctx %>/index.jsp">Retour à l'accueil</a></p>
<%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>

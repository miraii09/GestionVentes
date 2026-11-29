<%--
  ============================================================================================
  A RÉALISER PAR : MEMBRE C (Facturation, règlements, pilotage)
  ============================================================================================
  TÂCHE DANS CE FICHIER : création d'une facture : choix des BL du client, quantités à facturer (reste à facturer affiché).

  Modèle à suivre (voir clients/liste.jsp du Membre A) :
      <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
      <% request.setAttribute("titre", "Mon titre"); %>
      <%@ include file="/WEB-INF/jsp/commun/header.jsp" %>
      ... contenu (aucun SQL, aucune logique métier) ...
      <%@ include file="/WEB-INF/jsp/commun/footer.jsp" %>
  Règles : toute valeur texte affichée passe par HtmlUtil.esc(...) ; jsp:useBean / jsp:getProperty pour les beans
  reçus de la servlet ; boutons masqués avec AuthFilter.peutEcrire(utilConnecte, "segment").
  ============================================================================================
--%>

<%--
  ============================================================================================
  A RÉALISER PAR : MEMBRE B (Commandes et livraisons)
  ============================================================================================
  TÂCHE DANS CE FICHIER : création d'un BL depuis une commande : quantités à livrer (reste à livrer affiché pour chaque ligne).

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

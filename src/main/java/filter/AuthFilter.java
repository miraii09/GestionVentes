package filter;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Utilisateur;

/**
 * Contrôle d'accès (règle R12) : s'applique à TOUTES les URL de l'application.
 *
 *  1. Fixe l'encodage UTF-8 de la requête (accents des formulaires).
 *  2. Laisse passer les ressources publiques (login, logout, ping, css).
 *  3. Sans utilisateur en session  -> redirection vers /login.
 *  4. Avec utilisateur             -> vérifie le rôle d'après la MATRICE ci-dessous :
 *        GET / HEAD                = droit de LECTURE du premier segment de l'URL (ex. /clients)
 *        POST, PUT, DELETE...      = droit d'ÉCRITURE du premier segment
 *        GET ?action=nouveau|modifier (affichage d'un formulaire d'ajout / de modification) = droit d'ÉCRITURE
 *     Rôle insuffisant -> réponse 403 (page d'erreur).
 *
 * Règle d'équipe : AUCUNE modification de données ne passe par GET (toujours doPost).
 * Les JSP utilisent {@link #peutLire} et {@link #peutEcrire} pour masquer les liens/boutons non autorisés,
 * mais la VRAIE protection est ce filtre (côté serveur).
 *
 * Pour changer un droit : modifier UNIQUEMENT les deux tables LECTURE et ECRITURE (et prévenir le Membre A).
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = "/*")
public class AuthFilter implements Filter {

    private static final String A = Utilisateur.ROLE_ADMIN;
    private static final String C = Utilisateur.ROLE_COMMERCIAL;
    private static final String M = Utilisateur.ROLE_MAGASINIER;
    private static final String T = Utilisateur.ROLE_COMPTABLE;

    /** Premiers segments d'URL accessibles sans être connecté. */
    private static final Set<String> PUBLIC = Set.of("login", "login.jsp", "logout", "ping", "css", "favicon.ico");

    /** Qui peut CONSULTER (GET) chaque ressource. */
    private static final Map<String, Set<String>> LECTURE = Map.of(
            "utilisateurs", Set.of(A),
            "clients", Set.of(A, C, T),
            "produits", Set.of(A, C, M, T),
            "commandes", Set.of(A, C, M, T),
            "bl", Set.of(A, C, M, T),
            "factures", Set.of(A, C, T),
            "reglements", Set.of(A, T),
            "dashboard", Set.of(A, C, M, T));

    /** Qui peut MODIFIER (POST) chaque ressource. */
    private static final Map<String, Set<String>> ECRITURE = Map.of(
            "utilisateurs", Set.of(A),
            "clients", Set.of(C),
            "produits", Set.of(A, M),
            "commandes", Set.of(C),
            "bl", Set.of(M),
            "factures", Set.of(T),
            "reglements", Set.of(T),
            "dashboard", Set.<String>of());

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 1. Encodage (doit être fixé avant tout appel à getParameter)
        req.setCharacterEncoding("UTF-8");

        String segment = premierSegment(req.getServletPath());

        // 2. Ressources publiques
        if (PUBLIC.contains(segment)) {
            chain.doFilter(request, response);
            return;
        }

        // 3. Authentification
        Utilisateur u = utilisateurConnecte(req);
        if (u == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Pages protégées : ne pas les garder en cache navigateur (bouton "retour" après déconnexion)
        resp.setHeader("Cache-Control", "no-store");

        // 4. Autorisation par rôle
        String methode = req.getMethod();
        boolean lecture = "GET".equalsIgnoreCase(methode) || "HEAD".equalsIgnoreCase(methode);
        String action = req.getParameter("action");
        if (lecture && ("nouveau".equals(action) || "modifier".equals(action))) {
            lecture = false; // un formulaire d'ajout / de modification exige le droit d'écriture
        }
        boolean autorise = lecture ? peutLire(u, segment) : peutEcrire(u, segment);
        if (!autorise) {
            req.setAttribute("erreur", "Accès refusé : votre profil ne permet pas d'effectuer cette opération.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher("/WEB-INF/jsp/commun/erreur.jsp").forward(req, resp);
            return;
        }
        chain.doFilter(request, response);
    }

    /** Vrai si l'utilisateur peut consulter la ressource (segment d'URL : "clients", "bl"...). */
    public static boolean peutLire(Utilisateur u, String segment) {
        return autorise(u, LECTURE, segment);
    }

    /** Vrai si l'utilisateur peut modifier la ressource (segment d'URL : "clients", "bl"...). */
    public static boolean peutEcrire(Utilisateur u, String segment) {
        return autorise(u, ECRITURE, segment);
    }

    private static boolean autorise(Utilisateur u, Map<String, Set<String>> matrice, String segment) {
        if (u == null) {
            return false;
        }
        Set<String> roles = matrice.get(segment);
        if (roles == null) {
            return true; // ressource hors matrice (ex. index.jsp) : être connecté suffit
        }
        for (String role : roles) {
            if (u.hasRole(role)) {
                return true;
            }
        }
        return false;
    }

    /** "/clients" -> "clients" ; "/css/style.css" -> "css" ; "/" ou "" -> "". */
    private static String premierSegment(String servletPath) {
        if (servletPath == null || servletPath.length() <= 1) {
            return "";
        }
        String s = servletPath.substring(1);
        int i = s.indexOf('/');
        return i < 0 ? s : s.substring(0, i);
    }

    /** Utilisateur authentifié de la session, ou null. */
    private static Utilisateur utilisateurConnecte(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object o = session.getAttribute("utilisateur");
        if (o instanceof Utilisateur) {
            Utilisateur u = (Utilisateur) o;
            if (u.getIdUtilisateur() > 0) {
                return u;
            }
        }
        return null;
    }
}

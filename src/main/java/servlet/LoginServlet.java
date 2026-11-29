package servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Utilisateur;
import service.AuthService;
import util.MetierException;

/** Connexion : GET affiche le formulaire, POST vérifie les identifiants et ouvre la session. */
@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VUE_LOGIN = "/login.jsp";

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("utilisateur") != null) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
            return;
        }
        req.getRequestDispatcher(VUE_LOGIN).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String motDePasse = req.getParameter("motdepasse");
        try {
            Utilisateur u = authService.authentifier(email, motDePasse);

            // Nouvelle session à chaque connexion (protection contre la fixation de session)
            HttpSession ancienne = req.getSession(false);
            if (ancienne != null) {
                ancienne.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("utilisateur", u);
            session.setMaxInactiveInterval(30 * 60);
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
        } catch (MetierException e) {
            if (e.getCause() != null) {
                log("Erreur technique lors de la connexion", e.getCause());
            }
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("email", email == null ? "" : email.trim());
            req.getRequestDispatcher(VUE_LOGIN).forward(req, resp);
        }
    }
}

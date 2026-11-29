package servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.DBConnection;

/**
 * Test de démarrage (guide d'équipe, section 4) : ouvre une connexion SQL Server et affiche "OK".
 * URL : http://localhost:8080/GestionVentes/ping
 *
 * A SUPPRIMER (ou protéger) avant le rendu : cette page est publique et affiche un message d'erreur technique.
 */
@WebServlet(name = "PingServlet", urlPatterns = "/ping")
public class PingServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        try (Connection cnx = DBConnection.getConnection()) {
            out.println("OK - connexion à SQL Server établie (base : " + cnx.getCatalog() + ")");
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("ERREUR - " + e.getMessage());
            if (e.getCause() != null) {
                out.println("Cause : " + e.getCause());
            }
        }
    }
}

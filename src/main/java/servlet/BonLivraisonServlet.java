package servlet;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.BonLivraison;
import service.LivraisonService;
import util.MetierException;

@WebServlet("/bl")
public class BonLivraisonServlet extends HttpServlet {

    private final LivraisonService service = new LivraisonService();
    private static final String VUES = "/WEB-INF/jsp/bl/";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if (action == null) action = "liste";
        try {
            switch (action) {
                case "nouveau": {
                    BonLivraison b = service.preparerNouveau(entier(req.getParameter("idCommande"), "commande"));
                    req.setAttribute("bl", b);
                    forward(req, resp, "nouveau.jsp");
                    return;
                }
                case "detail": {
                    req.setAttribute("bl", service.detail(entier(req.getParameter("id"), "BL")));
                    forward(req, resp, "detail.jsp");
                    return;
                }
                default: {
                    String idc = req.getParameter("idCommande");
                    Integer filtre = (idc == null || idc.isEmpty()) ? null : entier(idc, "commande");
                    req.setAttribute("liste", service.lister(filtre));
                    forward(req, resp, "liste.jsp");
                }
            }
        } catch (MetierException e) {
            if (e.getCause() != null) log("Erreur technique BL", e.getCause());
            req.setAttribute("erreur", e.getMessage());
            try {
                req.setAttribute("liste", service.lister(null));
            } catch (MetierException ignored) { }
            forward(req, resp, "liste.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        String ctx = req.getContextPath();
        try {
            if ("creer".equals(action)) {
                int idCommande = entier(req.getParameter("idCommande"), "commande");
                Map<Integer, Integer> quantites = new HashMap<>();
                for (String nom : req.getParameterMap().keySet()) {
                    if (!nom.startsWith("qte_")) continue;
                    int idLigne = entier(nom.substring(4), "ligne");
                    String v = req.getParameter(nom).trim();
                    quantites.put(idLigne, v.isEmpty() ? 0 : entier(v, "quantité"));
                }
                try {
                    int idBl = service.creer(idCommande, quantites);
                    req.getSession().setAttribute("flash", "Bon de livraison enregistré.");
                    resp.sendRedirect(ctx + "/bl?action=detail&id=" + idBl);
                } catch (MetierException e) {
            if (e.getCause() != null) log("Erreur technique BL", e.getCause());
                    BonLivraison b = service.preparerNouveau(idCommande);
                    req.setAttribute("bl", b);
                    req.setAttribute("erreur", e.getMessage());
                    forward(req, resp, "nouveau.jsp");
                }
            } else if ("annuler".equals(action)) {
                int id = entier(req.getParameter("id"), "BL");
                try {
                    service.annulerBl(id);
                    req.getSession().setAttribute("flash", "Bon de livraison annulé.");
                    resp.sendRedirect(ctx + "/bl?action=detail&id=" + id);
                } catch (MetierException e) {
            if (e.getCause() != null) log("Erreur technique BL", e.getCause());
                    req.setAttribute("bl", service.detail(id));
                    req.setAttribute("erreur", e.getMessage());
                    forward(req, resp, "detail.jsp");
                }
            } else {
                resp.sendRedirect(ctx + "/bl");
            }
        } catch (MetierException e) {
            if (e.getCause() != null) log("Erreur technique BL", e.getCause());
            req.setAttribute("erreur", e.getMessage());
            forward(req, resp, "liste.jsp");
        }
    }

    private int entier(String s, String nom) throws MetierException {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            throw new MetierException("Valeur invalide pour " + nom + ".");
        }
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp, String vue) throws ServletException, IOException {
        req.getRequestDispatcher(VUES + vue).forward(req, resp);
    }
}
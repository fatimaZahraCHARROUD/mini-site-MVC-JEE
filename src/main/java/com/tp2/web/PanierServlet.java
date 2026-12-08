package com.tp2.web;

import com.tp2.service.PanierService;
import com.tp2.service.RegleMetierException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.io.IOException;

@WebServlet("/panier")
public class PanierServlet extends HttpServlet {

     private PanierService getPanier(HttpServletRequest req) throws NamingException {
        HttpSession session = req.getSession();
        PanierService panier = (PanierService) session.getAttribute("panier");
        
        if (panier == null) {
             InitialContext ctx = new InitialContext();
            panier = (PanierService) ctx.lookup("java:module/PanierService");
            session.setAttribute("panier", panier);
        }
        return panier;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        try {
            req.setAttribute("panier", getPanier(req));
            req.getRequestDispatcher("/WEB-INF/views/products/panier.jsp").forward(req, resp);
        } catch (NamingException e) {
            throw new ServletException("Erreur lors de l'accès au panier", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        String action = req.getParameter("action");
        HttpSession session = req.getSession();

        try {
            PanierService panier = getPanier(req);

            if ("ajouter".equals(action)) {
                long produitId = Long.parseLong(req.getParameter("produitId"));
                int quantite = Integer.parseInt(req.getParameter("quantite"));
                panier.ajouter(produitId, quantite);
                session.setAttribute("flash", "Produit ajouté au panier.");
                resp.sendRedirect(req.getContextPath() + "/produits");
                return;
            } 
            
            if ("retirer".equals(action)) {
                long produitId = Long.parseLong(req.getParameter("produitId"));
                panier.retirer(produitId);
            } 
            
            if ("commander".equals(action)) {
                panier.commander();
                 session.removeAttribute("panier");
                session.setAttribute("flash", "Commande validée avec succès !");
            }

        } catch (RegleMetierException e) {
             session.setAttribute("flash", "Erreur : " + e.getMessage());
        } catch (NamingException | NumberFormatException e) {
            throw new ServletException(e);
        }

        resp.sendRedirect(req.getContextPath() + "/panier");
    }
}
package com.tp2.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

 import com.tp2.service.VenteService;
import com.tp2.service.RegleMetierException;
import com.tp2.service.StockInsuffisantException;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

     @EJB
    private VenteService venteService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        long produitId;
        int quantite;
        try {
            produitId = Long.parseLong(req.getParameter("produitId"));
            quantite  = Integer.parseInt(req.getParameter("quantite"));
        } catch (NumberFormatException e) {
            req.getSession().setAttribute("flash", "Quantité invalide.");
            resp.sendRedirect(req.getContextPath() + "/produits");
            return;
        }

        try {
             venteService.vendre(produitId, quantite);
            req.getSession().setAttribute("flash", "Vente enregistrée.");
            
        } catch (StockInsuffisantException e) {
             req.getSession().setAttribute("flash", "Stock insuffisant : " + e.getMessage());
            
        } catch (RegleMetierException e) {
             req.getSession().setAttribute("flash", "Erreur métier : " + e.getMessage());
        }
        
        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
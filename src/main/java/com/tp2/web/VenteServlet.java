package com.tp2.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

import com.tp2.dao.DonneesException;
import com.tp2.dao.StockInsuffisantException;
import com.tp2.dao.VenteDao;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDao venteDao;

    @Override
    public void init() {
        venteDao = (VenteDao) getServletContext().getAttribute("venteDao");
    }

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
            venteDao.vendre(produitId, quantite);
            req.getSession().setAttribute("flash", "Vente enregistrée.");
        } catch (StockInsuffisantException e) {
            req.getSession().setAttribute("flash", "Stock insuffisant : " + e.getMessage());
        } catch (DonneesException e) {
            throw new ServletException(e);   // → erreur-bd.jsp
        }
        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
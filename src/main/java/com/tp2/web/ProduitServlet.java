
package com.tp2.web;

import com.tp2.model.Produit;
import com.tp2.dao.ProduitDao;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private ProduitDao dao;

    @Override
    public void init() {

        dao = (ProduitDao) getServletContext()
                .getAttribute("produitDao");
    }

   

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        // Ajouter un nouveau produit
        if ("new".equals(action)) {

            req.setAttribute("produit", new Produit());

            req.getRequestDispatcher(
                "/WEB-INF/views/products/form.jsp"
            ).forward(req, resp);

            return;
        }

        // Modifier un produit
        if ("edit".equals(action)) {

            String idStr = req.getParameter("id");

            try {

                Long id = Long.parseLong(idStr);

                Produit p = dao.trouverParId(id).orElse(null);

                if (p == null) {
                    resp.sendError(
                        HttpServletResponse.SC_NOT_FOUND
                    );
                    return;
                }

                req.setAttribute("produit", p);

                req.getRequestDispatcher(
                    "/WEB-INF/views/products/form.jsp"
                ).forward(req, resp);

            } catch (NumberFormatException e) {

                resp.sendError(
                    HttpServletResponse.SC_NOT_FOUND
                );
            }

            return;
        }

        // Recherche et tri
        String recherche = req.getParameter("q");
        String tri = req.getParameter("tri");

        List<Produit> liste = dao.rechercher(recherche, tri);

        req.setAttribute("produits", liste);

        req.getRequestDispatcher(
            "/WEB-INF/views/products/liste.jsp"
        ).forward(req, resp);
    }


    

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");

        // Supprimer un produit
        if ("delete".equals(action)) {

            String idStr = req.getParameter("id");

            try {
                if (idStr != null) {
                    dao.supprimer(Long.parseLong(idStr));
                    req.getSession().setAttribute("flash", "Produit supprimé avec succès.");
                }
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            } catch (com.tp2.dao.ContrainteException e) {
                // 👈 CATCH THE CONSTRAINT EXCEPTION HERE
                req.getSession().setAttribute("flash", e.getMessage());
            }

            resp.sendRedirect(req.getContextPath() + "/produits");
            return;
        }      


        // Récupérer les données du formulaire
        String idStr = req.getParameter("id");

        Long id = (idStr != null && !idStr.isEmpty())
                ? Long.parseLong(idStr)
                : null;

        Produit p = new Produit();

        p.setId(id);
        p.setNom(req.getParameter("nom"));
        p.setDescription(req.getParameter("description"));


        // Validation
        Map<String, String> erreurs = new HashMap<>();

        String nom = p.getNom();

        if (nom == null || nom.trim().isEmpty()) {

            erreurs.put("nom", "Le nom est obligatoire.");

        } else if (nom.trim().length() < 2
                || nom.trim().length() > 50) {

            erreurs.put(
                "nom",
                "Le nom doit faire entre 2 et 50 caractères."
            );

        } else {

            p.setNom(nom.trim());
        }


        String prixStr = req.getParameter("prix");

        if (prixStr == null || prixStr.trim().isEmpty()) {

            erreurs.put("prix", "Le prix est obligatoire.");

        } else {

            try {

                BigDecimal prix = new BigDecimal(prixStr.trim());

                if (prix.compareTo(BigDecimal.ZERO) <= 0) {

                    erreurs.put(
                        "prix",
                        "Le prix doit être strictement positif."
                    );

                } else {

                    p.setPrix(prix);
                }

            } catch (NumberFormatException e) {

                erreurs.put(
                    "prix",
                    "Le prix doit être un nombre valide."
                );
            }
        }


        String stockStr = req.getParameter("stock");

        if (stockStr == null || stockStr.trim().isEmpty()) {

            p.setStock(0);

        } else {

            try {

                int stock = Integer.parseInt(stockStr.trim());

                if (stock < 0) {

                    erreurs.put(
                        "stock",
                        "Le stock doit être supérieur ou égal à 0."
                    );

                } else {

                    p.setStock(stock);
                }

            } catch (NumberFormatException e) {

                erreurs.put(
                    "stock",
                    "Le stock doit être un nombre entier."
                );
            }
        }


        String desc = p.getDescription();

        if (desc != null && desc.length() > 255) {

            erreurs.put(
                "description",
                "La description ne doit pas dépasser 255 caractères."
            );
        }


        // Afficher les erreurs
        
        if (!erreurs.isEmpty()) {

            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", p);

            req.getRequestDispatcher(
                "/WEB-INF/views/products/form.jsp"
            ).forward(req, resp);

            return;
        }


       

        if (id == null) {

            dao.creer(p);

        } else {

            dao.modifier(p);
        }

        req.getSession().setAttribute(
            "flash",
            "Le produit « " + p.getNom() +
            " » a été enregistré."
        );

        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}

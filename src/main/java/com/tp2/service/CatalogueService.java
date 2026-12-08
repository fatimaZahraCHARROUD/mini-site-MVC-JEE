package com.tp2.service;

import com.tp2.dao.ProduitDao;
import com.tp2.dao.VenteDao;
import com.tp2.model.Produit;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;

@Stateless
public class CatalogueService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public List<Produit> lister(String motCle, String tri) {
        return produitDao.rechercher(motCle, tri);
    }

    public Optional<Produit> trouver(long id) {
        return produitDao.trouverParId(id);
    }

    public Produit enregistrer(Produit produit) {
        if (produit.getNom() == null || produit.getNom().isBlank()) {
            throw new RegleMetierException("Le nom est obligatoire.");
        }
        if (produit.getPrix() == null || produit.getPrix().signum() < 0) {
            throw new RegleMetierException("Le prix doit être positif.");
        }

        if (produit.getId() == null) {
            return produitDao.creer(produit);
        } else {
            produitDao.modifier(produit);
            return produit;
        }
    }

    public void supprimer(long id) {
        // Business rule: Refuse deletion if the product has been sold
        if (venteDao.compterPourProduit(id) > 0) {
            throw new RegleMetierException("Produit déjà vendu : suppression refusée.");
        }
        produitDao.supprimer(id);
    }
}
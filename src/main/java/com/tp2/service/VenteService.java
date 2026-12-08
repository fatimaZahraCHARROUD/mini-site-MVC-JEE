package com.tp2.service;

import com.tp2.dao.ProduitDao;
import com.tp2.dao.VenteDao;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

@Stateless
public class VenteService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public void vendre(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("Quantité invalide.");
        }
        if (!produitDao.diminuerStock(produitId, quantite)) {
            throw new StockInsuffisantException("Stock insuffisant pour le produit ID: " + produitId);
        }
        venteDao.enregistrer(produitId, quantite);
    }
}
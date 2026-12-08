package com.tp2.service;

import com.tp2.model.LignePanier;
import com.tp2.model.Produit;
import com.tp2.service.AuditService;
import com.tp2.service.CatalogueService;
import com.tp2.service.RegleMetierException;
import com.tp2.service.VenteService;

import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;
import jakarta.ejb.StatefulTimeout;
import jakarta.inject.Inject;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Stateful
@StatefulTimeout(value = 20, unit = TimeUnit.MINUTES) 
public class PanierService implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private CatalogueService catalogue;

    @Inject
    private VenteService venteService;

    @Inject 
    private AuditService auditService;
    
    private Map<Long, LignePanier> lignes = new LinkedHashMap<>();

    public void ajouter(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité doit être positive.");
        }

        Produit p = catalogue.trouver(produitId)
                .orElseThrow(() -> new RegleMetierException("Produit inconnu."));

        if (lignes.containsKey(produitId)) {
            LignePanier existante = lignes.get(produitId);
            lignes.put(produitId, new LignePanier(p, existante.getQuantite() + quantite));
        } else {
            lignes.put(produitId, new LignePanier(p, quantite));
        }
    }

    public void retirer(long produitId) {
        lignes.remove(produitId);
    }

    public List<LignePanier> getLignes() {
        return new ArrayList<>(lignes.values());
    }

    public BigDecimal getTotal() {
        return lignes.values().stream()
                .map(LignePanier::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

   @Remove(retainIfException = true)
    public void commander() {
        if (lignes.isEmpty()) {
            throw new RegleMetierException("Le panier est vide.");
        }

        try {
            for (LignePanier ligne : lignes.values()) {
                venteService.vendre(ligne.getProduit().getId(), ligne.getQuantite());
            }
            
            auditService.journaliser("COMMANDE RÉUSSIE : " + lignes.size() + " produit(s).");
            lignes.clear();
            
        } catch (RegleMetierException e) {
            auditService.journaliser("COMMANDE ÉCHOUÉE : " + e.getMessage());
            throw e; 
        }
    }
}
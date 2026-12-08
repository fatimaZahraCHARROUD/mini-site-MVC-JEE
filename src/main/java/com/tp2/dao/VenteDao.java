package com.tp2.dao;

import com.tp2.model.Vente;
import java.util.List;

public interface VenteDao {
    void enregistrer(long produitId, int quantite);
    long compterPourProduit(long produitId);
    
    List<Vente> historique(); // keep this for your views
}
package com.tp2.dao;

import com.tp2.model.Vente;
import java.util.List;

public interface VenteDao {
    void vendre(long produitId, int quantite);
    List<Vente> historique(); 
}
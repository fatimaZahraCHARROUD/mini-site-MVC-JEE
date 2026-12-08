package com.tp2.dao;

import com.tp2.model.Produit;
import java.util.List;
import java.util.Optional;

public interface ProduitDao {
    List<Produit> trouverTous();
    List<Produit> rechercher(String motCle, String tri);
    Optional<Produit> trouverParId(long id);
    Produit creer(Produit p);
    void modifier(Produit p);
    void supprimer(long id);
    
    boolean diminuerStock(long id, int quantite);
}
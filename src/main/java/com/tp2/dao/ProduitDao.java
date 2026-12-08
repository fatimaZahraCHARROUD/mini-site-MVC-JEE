
package com.tp2.dao;

import java.util.List;
import java.util.Optional;
import com.tp2.model.Produit;

public interface ProduitDao {

    List<Produit> trouverTous();

    List<Produit> rechercher(String motCle, String tri);

    Optional<Produit> trouverParId(long id);

    Produit creer(Produit produit);

    void modifier(Produit produit);

    void supprimer(long id);
}

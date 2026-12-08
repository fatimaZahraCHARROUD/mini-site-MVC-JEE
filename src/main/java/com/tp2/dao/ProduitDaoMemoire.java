
package com.tp2.dao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.tp2.model.Produit;

public class ProduitDaoMemoire implements ProduitDao {

 
	private final Map<Long, Produit> produits =
            new ConcurrentHashMap<>();

    private final AtomicLong sequence = new AtomicLong(0);


    public ProduitDaoMemoire() {

        creer(new Produit(null, "Laptop", "Dell XPS 13",
                new java.math.BigDecimal("9500.00"), 5));

        creer(new Produit(null, "Souris", "Logitech MX Master",
                new java.math.BigDecimal("650.00"), 20));
    }

    //Récupérer tous les produits
    @Override
    public List<Produit> trouverTous() {

        List<Produit> list =
                new ArrayList<>(produits.values());

        list.sort(Comparator.comparing(Produit::getId));

        return list;
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {

        List<Produit> list =
                new ArrayList<>(produits.values());

        if (motCle != null && !motCle.trim().isEmpty()) {

            String recherche = motCle.trim().toLowerCase();

            list.removeIf(p ->
                !p.getNom().toLowerCase().contains(recherche)
            );
        }

        if (tri == null || tri.isEmpty()) {
            tri = "nom";
        }

        switch (tri) {

            case "nom":
                list.sort(Comparator.comparing(
                    Produit::getNom,
                    String.CASE_INSENSITIVE_ORDER
                ));
                break;

            case "prix":
                list.sort(Comparator.comparing(Produit::getPrix));
                break;

            case "prix_desc":
                list.sort(
                    Comparator.comparing(Produit::getPrix).reversed()
                );
                break;

            case "stock":
                list.sort(Comparator.comparingInt(Produit::getStock));
                break;

            default:
                list.sort(Comparator.comparing(
                    Produit::getNom,
                    String.CASE_INSENSITIVE_ORDER
                ));
        }

        return list;
    }

    @Override
    public Optional<Produit> trouverParId(long id) {

        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {

        Long id = sequence.incrementAndGet();

        produit.setId(id);

        produits.put(id, produit);

        return produit;
    }

    @Override
    public void modifier(Produit produit) {

        if (produit.getId() != null &&
                produits.containsKey(produit.getId())) {

            produits.put(produit.getId(), produit);
        }
    }

    @Override
    public void supprimer(long id) {

        produits.remove(id);
    }
}

package com.tp2.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

import com.tp2.model.Vente;

import com.tp2.web.FabriqueConnexion;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) {
        if (quantite <= 0)
            throw new DonneesException("Quantité invalide");

        Connection cn = null;
        try {
            cn = FabriqueConnexion.getConnexion();
            cn.setAutoCommit(false);

            // 1. Lire prix + stock actuels (verrou pessimiste)
            BigDecimal prix;
            int stock;
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT prix, stock FROM produit WHERE id = ? FOR UPDATE")) {
                ps.setLong(1, produitId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new DonneesException("Produit inconnu : " + produitId);
                    prix  = rs.getBigDecimal("prix");
                    stock = rs.getInt("stock");
                }
            }

            if (stock < quantite)
                throw new StockInsuffisantException(
                        "Stock insuffisant : " + stock + " restant(s)");

            // 2. Décrémenter stock
            try (PreparedStatement ps = cn.prepareStatement(
                    "UPDATE produit SET stock = stock - ? WHERE id = ?")) {
                ps.setInt(1, quantite);
                ps.setLong(2, produitId);
                ps.executeUpdate();
            }

            // 3. Insérer la vente (prix figé au moment de la transaction)
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)")) {
                ps.setLong(1, produitId);
                ps.setInt(2, quantite);
                ps.setBigDecimal(3, prix);
                ps.executeUpdate();
            }

            cn.commit();
        } catch (SQLException e) {
            rollbackQuietly(cn);
            throw new DonneesException("Erreur lors de la vente", e);
        } catch (RuntimeException e) {
            rollbackQuietly(cn);
            throw e;
        } finally {
            if (cn != null) {
                try { cn.setAutoCommit(true); cn.close(); }
                catch (SQLException ignored) {}
            }
        }
    }

    private void rollbackQuietly(Connection cn) {
        if (cn != null) try { cn.rollback(); } catch (SQLException ignored) {}
    }
    
    @Override
    public List<Vente> historique() {
        String sql = "SELECT v.id, v.date_vente, v.quantite, v.prix_unitaire,"+
                   "p.nom AS produit_nom,"+
                   "(v.quantite * v.prix_unitaire) AS total"+
           " FROM vente v "+
           " JOIN produit p ON p.id = v.produit_id"+
           " ORDER BY v.date_vente DESC";
            
        List<Vente> list = new java.util.ArrayList<>();
        try (Connection cn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
             
            while (rs.next()) {
                Vente v = new Vente();
                v.setId(rs.getLong("id"));
                v.setDateVente(rs.getTimestamp("date_vente").toLocalDateTime());
                v.setProduitNom(rs.getString("produit_nom"));
                v.setQuantite(rs.getInt("quantite"));
                v.setPrixUnitaire(rs.getBigDecimal("prix_unitaire"));
                v.setTotal(rs.getBigDecimal("total"));
                list.add(v);
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la récupération de l'historique", e);
        }
        return list;
    }
    
}
package com.tp2.dao;

import com.tp2.model.Produit;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.annotation.Resource;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

@ApplicationScoped
public class ProduitDaoJdbc implements ProduitDao {

    private static final String COLS = "id, nom, description, prix, stock";

    @Resource(name = "jdbc/boutique")
    private DataSource ds;

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String triEffectif = (tri == null) ? "nom" : tri;
        String orderBy;
        switch (triEffectif) {
            case "prix": orderBy = "prix ASC"; break;
            case "prix_desc": orderBy = "prix DESC"; break;
            case "stock": orderBy = "stock ASC"; break;
            default: orderBy = "nom ASC"; break;
        }

        boolean filtre = motCle != null && !motCle.isBlank();
        String sql = "SELECT " + COLS + " FROM produit"
                   + (filtre ? " WHERE nom LIKE ?" : "")
                   + " ORDER BY " + orderBy;

        List<Produit> resultat = new ArrayList<>();
        try (Connection cn = ds.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            if (filtre) ps.setString(1, "%" + motCle + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultat.add(versProduit(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche de produits", e);
        }
        return resultat;
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        String sql = "SELECT " + COLS + " FROM produit WHERE id = ?";
        try (Connection cn = ds.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versProduit(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la lecture du produit " + id, e);
        }
    }

    @Override
    public Produit creer(Produit p) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
        try (Connection cn = ds.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getNom());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrix());
            ps.setInt(4, p.getStock());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) p.setId(keys.getLong(1));
            }
            return p;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création du produit", e);
        }
    }

    @Override
    public void modifier(Produit p) {
        String sql = "UPDATE produit SET nom=?, description=?, prix=?, stock=? WHERE id=?";
        try (Connection cn = ds.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrix());
            ps.setInt(4, p.getStock());
            ps.setLong(5, p.getId());
            if (ps.executeUpdate() == 0)
                throw new RuntimeException("Produit introuvable : " + p.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la modification du produit", e);
        }
    }

    @Override
    public void supprimer(long id) {
        String sql = "DELETE FROM produit WHERE id = ?";
        try (Connection cn = ds.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression du produit", e);
        }
    }

    @Override
    public boolean diminuerStock(long id, int quantite) {
        String sql = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (Connection cn = ds.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setLong(2, id);
            ps.setInt(3, quantite);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la diminution du stock", e);
        }
    }

    private Produit versProduit(ResultSet rs) throws SQLException {
        Produit p = new Produit();
        p.setId(rs.getLong("id"));
        p.setNom(rs.getString("nom"));
        p.setDescription(rs.getString("description"));
        p.setPrix(rs.getBigDecimal("prix"));
        p.setStock(rs.getInt("stock"));
        return p;
    }
}
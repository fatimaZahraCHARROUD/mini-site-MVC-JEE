package com.tp2.dao;

import com.tp2.model.Vente;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.annotation.Resource;

import javax.sql.DataSource;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

@ApplicationScoped
public class VenteDaoJdbc implements VenteDao {

    @Resource(name = "jdbc/boutique")
    private DataSource ds;

    @Override
    public void enregistrer(long produitId, int quantite) {
        String sql = "INSERT INTO vente (produit_id, quantite, prix_unitaire, date_vente) " +
                     "VALUES (?, ?, (SELECT prix FROM produit WHERE id = ?), NOW())";
        try (Connection cn = ds.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, produitId);
            ps.setInt(2, quantite);
            ps.setLong(3, produitId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'enregistrement de la vente", e);
        }
    }
    @Override
    public long compterPourProduit(long produitId) {
        String sql = "SELECT COUNT(*) FROM vente WHERE produit_id = ?";
        try (Connection cn = ds.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, produitId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du comptage des ventes", e);
        }
        return 0;
    }

    @Override
    public List<Vente> historique() {
        String sql = "SELECT v.id, v.date_vente, v.quantite, " +
                     "p.nom AS produit_nom " +
                     "FROM vente v " +
                     "JOIN produit p ON p.id = v.produit_id " +
                     "ORDER BY v.date_vente DESC";
            
        List<Vente> list = new ArrayList<>();
        try (Connection cn = ds.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
             
            while (rs.next()) {
                Vente v = new Vente();
                v.setId(rs.getLong("id"));
                v.setDateVente(rs.getTimestamp("date_vente").toLocalDateTime());
                v.setProduitNom(rs.getString("produit_nom"));
                v.setQuantite(rs.getInt("quantite"));
                // If your schema needs prix_unitaire to display, we can calculate it or fetch it
                list.add(v);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération de l'historique", e);
        }
        return list;
    }
}
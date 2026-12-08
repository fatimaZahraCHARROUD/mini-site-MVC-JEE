package com.tp2.service;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@Stateless
public class AuditService {

    @Resource(name = "jdbc/boutique")
    private DataSource ds;

  @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void journaliser(String message) {
        String sql = "INSERT INTO audit(date_audit, message) VALUES (NOW(), ?)";
        try (Connection cn = ds.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, message);
            ps.executeUpdate();
        } catch (SQLException e) {
            // On log l'erreur mais on ne fait pas échouer la vente pour autant
            System.err.println("Erreur d'audit : " + e.getMessage());
        }
    }
}
package com.tp2.web;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class FabriqueConnexion {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = FabriqueConnexion.class
                .getClassLoader().getResourceAsStream("db.properties")) {
            
            if (in == null) {
                throw new IllegalStateException("❌ db.properties introuvable dans le classpath (WEB-INF/classes)");
            }
            
            PROPS.load(in);
            System.out.println("✅ db.properties chargé avec succès !");
            System.out.println("   URL = " + PROPS.getProperty("db.url"));
            
            // Modern JDBC drivers register themselves automatically, 
            // but we keep this to be 100% sure the class is found.
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ Driver MySQL chargé avec succès !");

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("❌ Erreur d'initialisation de FabriqueConnexion : " + e.getMessage());
            throw new ExceptionInInitializerError(e);
        }
    }

    private FabriqueConnexion() {}

    public static Connection getConnexion() throws SQLException {
        // If you get an error here, it's usually a wrong password or port!
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password"));
    }
}
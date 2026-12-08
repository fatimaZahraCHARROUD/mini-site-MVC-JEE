package com.tp2.web;

import java.sql.Connection;
import java.sql.SQLException;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public final class FabriqueConnexion {

    private static DataSource dataSource;

    static {
        try {
            Context initCtx = new InitialContext();
            Context envCtx = (Context) initCtx.lookup("java:comp/env");
            dataSource = (DataSource) envCtx.lookup("jdbc/boutique");
            System.out.println("✅ DataSource Tomcat chargée avec succès !");
        } catch (NamingException e) {
            System.err.println("❌ Impossible de trouver la DataSource dans context.xml");
            throw new ExceptionInInitializerError(e);
        }
    }

    private FabriqueConnexion() {}

    public static Connection getConnexion() throws SQLException {
        return dataSource.getConnection();
    }
}
package com.tp2.listener;

import com.tp2.dao.ProduitDao;
import com.tp2.dao.ProduitDaoJdbc;
import com.tp2.dao.VenteDao;
import com.tp2.dao.VenteDaoJdbc;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        
        ProduitDao produitDao = new ProduitDaoJdbc();
        sce.getServletContext().setAttribute("produitDao", produitDao);
        
        VenteDao venteDao = new VenteDaoJdbc();
        sce.getServletContext().setAttribute("venteDao", venteDao);
        
        System.out.println(" DAO initialisés avec succès au démarrage de l'application.");
    }
}
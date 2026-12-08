package com.tp2.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

     private static final String LOGIN_OK = "admin";
    private static final String PASS_OK  = "password";

     @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
         req.getRequestDispatcher("/WEB-INF/views/log.jsp").forward(req, resp);
    }

     @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

         req.setCharacterEncoding("UTF-8");

        String login = req.getParameter("login");
        String pass = req.getParameter("password");

         if (LOGIN_OK.equals(login) && PASS_OK.equals(pass)) {
             HttpSession session = req.getSession(true);
            session.setAttribute("user", login);
            
             String destination = (String) session.getAttribute("redirectAfterLogin");
            if (destination != null) {
                session.removeAttribute("redirectAfterLogin"); // On nettoie
                resp.sendRedirect(destination); // On y retourne !
            } else {
                resp.sendRedirect(req.getContextPath() + "/dashboard"); // Sinon, dashboard par défaut
            }
        } else {
             req.setAttribute("erreur", "Identifiants incorrects.");
            req.setAttribute("login", login); // On garde ce qu'il a tapé
            
             req.getRequestDispatcher("/WEB-INF/views/log.jsp").forward(req, resp);
        }
    }
}
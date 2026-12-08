<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Mon Panier</title>
    <style>
        /* Un peu de style pour faire propre */
        body { font-family: sans-serif; padding: 40px; background: #f4f7f6; }
        table { width: 100%; border-collapse: collapse; background: white; margin-bottom: 20px; }
        th, td { padding: 12px; border: 1px solid #ddd; text-align: left; }
        th { background: #f8f9fa; }
        .flash { color: #155724; background: #d4edda; padding: 10px; margin-bottom: 15px; border-radius: 5px; }
        .erreur { color: #721c24; background: #f8d7da; padding: 10px; margin-bottom: 15px; border-radius: 5px; }
    </style>
</head>
<body>
    <h2>Mon Panier</h2>
    <a href="${pageContext.request.contextPath}/produits">← Retour au catalogue</a>
    <br><br>

    <c:if test="${not empty sessionScope.flash}">
        <div class="flash">${sessionScope.flash}</div>
        <c:remove var="flash" scope="session"/>
    </c:if>

    <c:choose>
        <c:when test="${empty panier.lignes}">
            <p>Votre panier est vide.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Produit</th>
                        <th>Quantité</th>
                        <th>Sous-total</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="ligne" items="${panier.lignes}">
                        <tr>
                            <td>${ligne.produit.nom}</td>
                            <td>${ligne.quantite}</td>
                            <td><fmt:formatNumber value="${ligne.sousTotal}" type="number" minFractionDigits="2"/> DH</td>
                            <td>
                                <form method="post" action="${pageContext.request.contextPath}/panier" style="margin:0;">
                                    <input type="hidden" name="action" value="retirer"/>
                                    <input type="hidden" name="produitId" value="${ligne.produit.id}"/>
                                    <button type="submit">Retirer</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
            
            <h3>Total : <fmt:formatNumber value="${panier.total}" type="number" minFractionDigits="2"/> DH</h3>
            
            <form method="post" action="${pageContext.request.contextPath}/panier">
                <input type="hidden" name="action" value="commander"/>
                <button type="submit" style="padding: 10px 20px; font-size: 1.1em; background: #27ae60; color: white; border: none; border-radius: 5px; cursor: pointer;">
                    ✅ Commander tout le panier
                </button>
            </form>
        </c:otherwise>
    </c:choose>
</body>
</html>
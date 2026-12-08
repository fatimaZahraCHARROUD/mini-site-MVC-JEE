Question 1
Que se passerait-il si ProduitServlet faisait new CatalogueService() au lieu d'utiliser @EJB ?

Si on faisait new CatalogueService(), l'objet créé ne serait pas un proxy EJB, mais un simple objet Java. Par conséquent :

Les champs annotés @Inject (ProduitDao, VenteDao) resteraient à null, provoquant une NullPointerException dès le premier appel.

Aucune transaction déclarative ne serait ouverte par le conteneur.

Aucun cycle de vie EJB (pooling, passivation) ne serait géré.

Les exceptions métier (@ApplicationException) n'auraient aucun effet transactionnel.

Conclusion : On perd tous les avantages du conteneur EJB.

Question 2
Comparez VenteDaoJdbc.vendre du TP 4 et VenteService.vendre. Où sont passés commit et rollback ? Les deux DAO ouvrent chacun leur propre connexion : pourquoi sont-ils pourtant dans la même transaction ?

Dans le TP 4, VenteDaoJdbc.vendre() gérait manuellement la transaction (setAutoCommit(false), commit(), rollback()). Dans le TP 5, ces instructions ont disparu du code applicatif : elles sont désormais prises en charge par le conteneur EJB.

Quand PanierServlet appelle PanierService.commander(), le conteneur ouvre une transaction JTA autour de cette méthode (transaction déclarative REQUIRED par défaut sur les méthodes d'un @Stateless et @Stateful). Cette transaction est associée au thread courant.

Lorsque ProduitDaoJdbc ou VenteDaoJdbc appellent ds.getConnection(), la DataSource étant déclarée avec JtaManaged = true dans resources.xml, le conteneur ne renvoie pas une nouvelle connexion indépendante. Il renvoie une connexion enrôlée dans la transaction JTA du thread. Les deux DAO partagent donc la même transaction physique. Le commit est exécuté à la sortie normale de commander(), et un rollback est déclenché si une exception système (ou @ApplicationException(rollback=true)) est levée.

Question 3
Retirez temporairement @ApplicationException de RegleMetierException puis tentez une vente impossible. Quelle exception la servlet reçoit-elle ? Que se passerait-il si StockInsuffisantException était une exception vérifiée (extends Exception) non annotée ?

Sans @ApplicationException : RegleMetierException (qui est une RuntimeException) est traitée comme une exception système. Le conteneur effectue un rollback, puis enveloppe l'exception dans une EJBException (ou EJBTransactionRolledbackException) avant de la remonter à la servlet. La servlet ne voit donc plus StockInsuffisantException directement ; elle doit faire e.getCause() pour récupérer la cause réelle.

Si StockInsuffisantException était une exception vérifiée non annotée : elle serait considérée par défaut comme une exception applicative SANS rollback. Le conteneur validerait les modifications déjà effectuées dans la transaction. Dans un panier de plusieurs produits, si la 2ème ligne échoue, la 1ère ligne serait validée → incohérence des stocks (vente partielle). C'est pourquoi il vaut mieux utiliser une RuntimeException annotée @ApplicationException(rollback = true).

Question 4
Pourquoi ne pas injecter PanierService avec @EJB dans un champ de PanierServlet ?

Un Servlet est un singleton (une seule instance créée au démarrage). Si on utilisait @EJB private PanierService panier;, le conteneur injecterait une seule instance de PanierService (ou un proxy vers une seule instance), partagée par tous les utilisateurs. Tous les utilisateurs verraient donc le même panier.

En faisant un lookup("java:module/PanierService") à la première visite et en stockant l'instance dans la HttpSession, on obtient une instance de Stateful par utilisateur : c'est exactement le comportement attendu d'un panier. On peut le vérifier avec deux navigateurs (Chrome et Firefox) : chacun a son propre panier
#  GESTION DE RÉSERVATIONS DE SALLES

Application Java/JPA pour la gestion des réservations de salles de réunion.

---

##  DESCRIPTION DU PROJET

Cette application permet de gérer les réservations de salles au sein d'une entreprise. Elle a été développée
avec Java et JPA/Hibernate et propose une interface console interactive permettant d'initialiser des données de test, 
d'exécuter des scénarios de test fonctionnels, de migrer la base de données, de générer des rapports de performance et de consulter les statistiques.

---

##  FONCTIONNALITÉS

- **Gestion des salles** : Création, modification, équipements, recherche multicritères
- **Gestion des utilisateurs** : Profils, services, historique des réservations
- **Gestion des réservations** : Création, validation automatique, gestion des conflits
- **Tests fonctionnels** : 5 scénarios de test automatisés
- **Rapports de performance** : Analyse des temps d'exécution et du cache Hibernate
- **Migration versionnée** : Évolution de la structure de la base de données

---

##  TECHNOLOGIES UTILISÉES

| Technologie | Rôle |
|-------------|------|
| Java 8+ | Langage de développement |
| JPA / Hibernate | ORM et persistance des données |
| H2 Database | Base de données en mémoire (développement) |
| MySQL | Base de données de production (optionnel) |
| Maven | Gestion des dépendances et build |

---

##  FONCTIONNEMENT DE L'APPLICATION

L'application démarre avec une bannière d'accueil suivie d'un menu interactif proposant 6 options principales.



---

### OPTION 1 : INITIALISER LES DONNÉES DE TEST

Cette option crée un jeu de données factices complet pour tester l'application. Elle génère automatiquement des équipements,
des utilisateurs, des salles et des réservations avec des relations cohérentes entre les entités. Les données sont créées de manière
aléatoire mais réaliste pour permettre une validation complète des fonctionnalités.

<img width="727" height="512" alt="image" src="https://github.com/user-attachments/assets/24ed5938-5104-4856-9345-77a42c2a17fa" />

<img width="710" height="401" alt="image" src="https://github.com/user-attachments/assets/34004365-1957-4fc5-8581-7cc77e22b7fc" />



---

### OPTION 2 : EXÉCUTER LES SCÉNARIOS DE TEST

Cette option lance une suite de 5 scénarios de test fonctionnels qui valident le bon fonctionnement de l'application :

- **Scénario 1** : Vérification des créneaux libres - Recherche les salles disponibles pour un créneau donné et vérifie que les salles déjà réservées
   sont correctement exclues.

  
<img width="788" height="530" alt="image" src="https://github.com/user-attachments/assets/95369317-6744-485e-8684-a34dfed6b6fc" />

  
- **Scénario 2** : Recherche multicritères - Teste les filtres par capacité, bâtiment, étage et équipements, ainsi que les combinaisons de critères.


<img width="685" height="380" alt="image" src="https://github.com/user-attachments/assets/dba44f48-7415-4fa4-8a7a-cf6238a2fcdb" />


- **Scénario 3** : Navigation paginée - Affiche les salles par pages et vérifie le bon fonctionnement de la pagination.


<img width="623" height="638" alt="image" src="https://github.com/user-attachments/assets/974be691-f7b7-4be2-ad23-9ef1554363d4" />
<img width="541" height="245" alt="image" src="https://github.com/user-attachments/assets/e71c8f00-c9b2-4f6b-ace3-9df0ee662a00" />



- **Scénario 4** : Gestion des conflits d'accès - Simule deux utilisateurs modifiant la même réservation simultanément pour tester l'optimistic locking.


<img width="975" height="655" alt="image" src="https://github.com/user-attachments/assets/e497033c-205a-490a-873e-7d5687fe7a2b" />


- **Scénario 5** : Évaluation des performances - Compare les temps d'exécution avec et sans cache pour mesurer l'efficacité du cache Hibernate.

<img width="732" height="682" alt="image" src="https://github.com/user-attachments/assets/d27f12cf-d103-45f7-b074-3d84df50440c" />



---

### OPTION 3 : EXÉCUTER LA MIGRATION

Cette option permet de faire évoluer la structure de la base de données vers la version 2.0. Elle exécute un script SQL qui ajoute 
de nouvelles colonnes aux tables existantes (service, poste, actif pour les utilisateurs ; code_salle, description pour les salles ; référence,
version pour les équipements ; statut, version pour les réservations). Le script crée également des index pour optimiser les performances et une table
d'historique pour tracer les migrations effectuées.


<img width="947" height="682" alt="image" src="https://github.com/user-attachments/assets/71223989-e5bb-4b43-b51b-db8e0fe42092" />


<img width="807" height="411" alt="image" src="https://github.com/user-attachments/assets/e809ca4a-1657-41b4-9d59-cc629ca95846" />


---

### OPTION 4 : GÉNÉRER UN RAPPORT DE PERFORMANCE

Cette option exécute une série de tests de performance sur les requêtes les plus utilisées de l'application. Elle mesure les temps d'exécution,
compte les requêtes SQL générées et analyse l'efficacité du cache. Un rapport détaillé est généré au format texte avec un horodatage pour permettre
un suivi dans le temps des performances de l'application.

<img width="726" height="627" alt="image" src="https://github.com/user-attachments/assets/82e8ce81-fa06-4039-9230-3f98014103a3" />
<img width="715" height="623" alt="image" src="https://github.com/user-attachments/assets/539f5c7c-b74d-47d9-88b6-dcfa46b47d0e" />



---

### OPTION 5 : VOIR LES STATISTIQUES

Cette option affiche un état des lieux complet de la base de données : nombre d'utilisateurs, de salles, d'équipements et de réservations,
avec le détail des réservations par statut (actives, annulées). Elle permet de vérifier rapidement la cohérence des données après les différentes opérations.

<img width="700" height="397" alt="image" src="https://github.com/user-attachments/assets/f00d429d-30cd-46ba-831c-e4deaa8cc9e5" />


---

### OPTION 6 : QUITTER

Cette option ferme proprement l'application en libérant les ressources utilisées (connexions à la base de données, sessions Hibernate) avant 
de terminer le processus.

<img width="782" height="387" alt="image" src="https://github.com/user-attachments/assets/656d1e0b-c7eb-4c80-8c4d-5db442263724" />


---

## ✅ CONCLUSION

L'application de gestion de réservations de salles est entièrement fonctionnelle et a été validée par l'exécution complète de tous les scénarios de test.
Elle démontre une architecture robuste basée sur les design patterns Repository et Service, une gestion efficace des conflits grâce à l'optimistic locking, 
et des performances optimisées par l'utilisation du cache Hibernate.



---

*Projet réalisé dans le cadre d'un exercice de développement d'applications d'entreprise avec Java et JPA/Hibernate.*

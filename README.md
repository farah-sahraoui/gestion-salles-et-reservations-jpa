# Système de Gestion des Réservations de Salles – JPA / Hibernate 

 ## Description:

Ce projet est une application Java développée avec JPA (Java Persistence API) et Hibernate permettant de gérer un système de réservation de salles. 
Il met en œuvre une architecture en couches basée sur le modèle Repository – Service – Entity, et permet d’effectuer des opérations avancées telles que
la recherche de salles disponibles, la recherche multi-critères et la pagination des résultats.
L’application utilise une base de données H2 en mémoire, ce qui permet d’exécuter et de tester facilement les fonctionnalités sans configuration externe.

## Objectifs du projet:

### Les objectifs principaux de ce projet sont :

#### Concevoir et implémenter les entités principales :

-Salle

-Réservation

-Utilisateur

-Équipement

#### Implémenter les relations entre les entités avec JPA :

-OneToMany

-ManyToOne

-ManyToMany

-Implémenter le pattern Repository pour l’accès aux données

-Implémenter le pattern Service pour la logique métier

#### Réaliser les fonctionnalités suivantes :

- Sauvegarde des salles
 
- Recherche des salles disponibles entre deux dates
 
- Recherche multi-critères
 
- Pagination des résultats
 
- Comptage des salles

### Technologies utilisées:

-Java 8

-JPA (Java Persistence API)

-Hibernate ORM 5.6

-Base de données H2 (In-Memory)

-Maven

-IntelliJ IDEA

### Structure du projet:

<img width="492" height="833" alt="image" src="https://github.com/user-attachments/assets/8b9a19f4-de55-4289-9a8e-669379e8712b" />


### Configuration:

##### Le fichier persistence.xml configure :

-le provider Hibernate

-la base de données H2

-la génération automatique des tables

-les entités du projet


### Exécution de l'application:

Exécuter la classe :

App.java

Sortie console attendue :


![WhatsApp Image 2026-02-24 at 16 38 57](https://github.com/user-attachments/assets/3279f375-2cf9-433b-874c-4d0d731d40b3)


Cette étape montre l’exécution de l’application après la configuration de Hibernate et des différentes couches (Repository et Service).
Une salle est créée puis sauvegardée dans la base de données H2 en mémoire à l’aide de JPA. Ensuite, les informations de la salle
enregistrée, telles que le nom, la capacité et le bâtiment, sont affichées dans la console pour vérifier que l’opération de persistance a été réalisée avec succès.


### Conception du diagramme de classes du système de réservation:


<img width="1135" height="461" alt="image" src="https://github.com/user-attachments/assets/e76ecb6b-b2be-49db-80cc-a994d31c6a76" />








Cette étape consiste à modéliser la structure du système à l’aide d’un diagramme de classes UML. Ce diagramme représente les principales
entités du système, à savoir Utilisateur, Salle, Réservation et Équipement, ainsi que leurs attributs et leurs relations.

Le diagramme montre qu’un Utilisateur peut effectuer plusieurs Réservations, tandis que chaque Réservation est associée à une seule Salle.
Il illustre également la relation Many-to-Many entre Salle et Équipement, ce qui signifie qu’une salle peut contenir plusieurs équipements
et qu’un équipement peut appartenir à plusieurs salles.Ce diagramme constitue une base essentielle pour l’implémentation des entités avec
JPA/Hibernate, car il permet de visualiser clairementla structure des données et les relations avant la création des classes Java et des tables 
dans la base de données.


### Conclusion:

Ce projet m’a permis de développer une application de gestion de réservation de salles en utilisant Java, JPA et Hibernate.
Il m’a permis de comprendre comment modéliser les entités, créer les relations entre elles et manipuler les données avec Hibernate.
J’ai également appris à utiliser une architecture en couches basée sur les patterns Repository et Service, ainsi qu’à implémenter 
des fonctionnalités importantes comme la recherche des salles disponibles, la recherche multi-critères et la pagination.
la gestion des bases de données. Il constitue une base solide pour le développement d’applications de gestion plus avancées.

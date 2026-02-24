package com.example.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe représentant un utilisateur du système de réservation.
 */
@Entity
@Table(name = "tbl_utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long utilisateurId;

    @NotBlank(message = "Veuillez renseigner le nom")
    @Column(nullable = false)
    private String nomUtilisateur;

    @NotBlank(message = "Veuillez renseigner le prénom")
    @Column(nullable = false)
    private String prenomUtilisateur;

    @NotBlank(message = "L'adresse email est requise")
    @Email(message = "Adresse email non valide")
    @Column(unique = true, nullable = false)
    private String emailUtilisateur;

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reservation> listeReservations = new ArrayList<>();

    public Utilisateur() {
    }

    public Utilisateur(String nomUtilisateur, String prenomUtilisateur, String emailUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
        this.prenomUtilisateur = prenomUtilisateur;
        this.emailUtilisateur = emailUtilisateur;
    }

    public Long getUtilisateurId() {
        return utilisateurId;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

    public String getPrenomUtilisateur() {
        return prenomUtilisateur;
    }

    public void setPrenomUtilisateur(String prenomUtilisateur) {
        this.prenomUtilisateur = prenomUtilisateur;
    }

    public String getEmailUtilisateur() {
        return emailUtilisateur;
    }

    public void setEmailUtilisateur(String emailUtilisateur) {
        this.emailUtilisateur = emailUtilisateur;
    }

    public List<Reservation> getListeReservations() {
        return listeReservations;
    }
}
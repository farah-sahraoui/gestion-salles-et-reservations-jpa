package com.example.util;

import java.util.List;

/**
 * Classe générique permettant de gérer les résultats paginés.
 * Elle contient les éléments de la page actuelle ainsi que les informations
 * nécessaires pour naviguer entre les pages.
 */
public class PaginationResult<T> {

    private List<T> elements;
    private int numeroPage;
    private int taillePage;
    private int nombreTotalPages;
    private long nombreTotalElements;

    /**
     * Constructeur principal.
     */
    public PaginationResult(List<T> elements,
                            int numeroPage,
                            int taillePage,
                            long nombreTotalElements) {

        this.elements = elements;
        this.numeroPage = numeroPage;
        this.taillePage = taillePage;
        this.nombreTotalElements = nombreTotalElements;

        calculerTotalPages();
    }

    /**
     * Calcule automatiquement le nombre total de pages.
     */
    private void calculerTotalPages() {

        if (taillePage == 0) {

            this.nombreTotalPages = 0;

        } else {

            this.nombreTotalPages =
                    (int) Math.ceil((double) nombreTotalElements / taillePage);
        }
    }

    /**
     * Retourne la liste des éléments de la page.
     */
    public List<T> getElements() {

        return elements;
    }

    /**
     * Retourne le numéro de la page actuelle.
     */
    public int getNumeroPage() {

        return numeroPage;
    }

    /**
     * Retourne la taille d'une page.
     */
    public int getTaillePage() {

        return taillePage;
    }

    /**
     * Retourne le nombre total de pages.
     */
    public int getNombreTotalPages() {

        return nombreTotalPages;
    }

    /**
     * Retourne le nombre total d'éléments.
     */
    public long getNombreTotalElements() {

        return nombreTotalElements;
    }

    /**
     * Vérifie s'il existe une page suivante.
     */
    public boolean existePageSuivante() {

        return numeroPage < nombreTotalPages;
    }

    /**
     * Vérifie s'il existe une page précédente.
     */
    public boolean existePagePrecedente() {

        return numeroPage > 1;
    }
}
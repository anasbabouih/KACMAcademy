/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : Paiement.java
 * Description  : Modèle représentant une cotisation / paiement d'un joueur de l'académie
 * Responsable(s) :
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy.models;

import java.io.Serializable;

public class Paiement implements Serializable {
    private String id;
    private String joueurNom;
    private String joueurId;
    private String categorie;
    private String periode;
    private int montantMad;
    private boolean paye;

    public Paiement(String id, String joueurNom, String categorie, String periode, int montantMad, boolean paye) {
        this(id, null, joueurNom, categorie, periode, montantMad, paye);
    }

    public Paiement(String id, String joueurId, String joueurNom, String categorie, String periode,
                    int montantMad, boolean paye) {
        this.id = id;
        this.joueurId = joueurId;
        this.joueurNom = joueurNom;
        this.categorie = categorie;
        this.periode = periode;
        this.montantMad = montantMad;
        this.paye = paye;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getJoueurNom() {
        return joueurNom;
    }

    public void setJoueurNom(String joueurNom) {
        this.joueurNom = joueurNom;
    }

    public String getJoueurId() {
        return joueurId;
    }

    public void setJoueurId(String joueurId) {
        this.joueurId = joueurId;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getPeriode() {
        return periode;
    }

    public void setPeriode(String periode) {
        this.periode = periode;
    }

    public int getMontantMad() {
        return montantMad;
    }

    public void setMontantMad(int montantMad) {
        this.montantMad = montantMad;
    }

    public boolean isPaye() {
        return paye;
    }

    public void setPaye(boolean paye) {
        this.paye = paye;
    }
}

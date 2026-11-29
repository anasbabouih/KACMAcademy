/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : Entrainement.java
 * Description  : Modèle représentant une séance d'entraînement ou un match
 * Responsable(s) :
 *   - ANAS BABOUIH
 *   - WIAME AKOUBRI
 *   - ZAINEB NEFZAOUI
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy.models;

import java.io.Serializable;

public class Entrainement implements Serializable {
    private String id;
    private String titre;
    private String date;
    private String heure;
    private String categorie;
    private boolean urgent;

    public Entrainement(String id, String titre, String date, String heure, String categorie, boolean urgent) {
        this.id = id;
        this.titre = titre;
        this.date = date;
        this.heure = heure;
        this.categorie = categorie;
        this.urgent = urgent;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getHeure() {
        return heure;
    }

    public void setHeure(String heure) {
        this.heure = heure;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public void setUrgent(boolean urgent) {
        this.urgent = urgent;
    }
}

/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : Joueur.java
 * Description  : Modèle représentant un joueur de l'académie
 * Responsable(s) :
 *   - WIAME AKOUBRI
 */
package com.kacm.academy.models;

import java.io.Serializable;

public class Joueur implements Serializable {
    private String id;
    private String nom;
    private String prenom;
    private String poste;
    private int age;
    private String categorie;
    private int matchJoues;
    private int butsMarques;
    private String statusMedical;
    private String piedFort;
    private String email;

    public Joueur(String id, String nom, String prenom, String poste, int age, String categorie, int matchJoues, int butsMarques, String statusMedical) {
        this(id, nom, prenom, poste, age, categorie, matchJoues, butsMarques, statusMedical, "Droitier");
    }

    public Joueur(String id, String nom, String prenom, String poste, int age, String categorie, int matchJoues, int butsMarques, String statusMedical, String piedFort) {
        this(id, nom, prenom, poste, age, categorie, matchJoues, butsMarques, statusMedical, piedFort, null);
    }

    public Joueur(String id, String nom, String prenom, String poste, int age, String categorie,
                  int matchJoues, int butsMarques, String statusMedical, String piedFort, String email) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.poste = poste;
        this.age = age;
        this.categorie = categorie;
        this.matchJoues = matchJoues;
        this.butsMarques = butsMarques;
        this.statusMedical = statusMedical;
        this.piedFort = piedFort != null && !piedFort.isEmpty() ? piedFort : "Droitier";
        this.email = email;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getPoste() {
        return poste;
    }

    public void setPoste(String poste) {
        this.poste = poste;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public int getMatchJoues() {
        return matchJoues;
    }

    public void setMatchJoues(int matchJoues) {
        this.matchJoues = matchJoues;
    }

    public int getButsMarques() {
        return butsMarques;
    }

    public void setButsMarques(int butsMarques) {
        this.butsMarques = butsMarques;
    }

    public String getStatusMedical() {
        return statusMedical;
    }

    public void setStatusMedical(String statusMedical) {
        this.statusMedical = statusMedical;
    }

    public String getPiedFort() {
        return piedFort != null ? piedFort : "Droitier";
    }

    public void setPiedFort(String piedFort) {
        this.piedFort = piedFort != null && !piedFort.isEmpty() ? piedFort : "Droitier";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return prenom + " " + nom;
    }
}

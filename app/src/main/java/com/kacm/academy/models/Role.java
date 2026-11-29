/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : Role.java
 * Description  : Énumération des 5 rôles acteurs de l'académie (Administrateur, Entraîneur, Staff Médical, Joueur, Prospecteur)
 * Responsable(s) :
 *   - ANAS BABOUIH
 *   - WIAME AKOUBRI
 *   - ZAINEB NEFZAOUI
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy.models;

import java.io.Serializable;

public enum Role implements Serializable {
    ADMINISTRATOR("Administrateur du Club", "Toutes catégories (Cadets • Juniors • Équipe A)"),
    ENTRAINEUR("Entraîneur", "Équipe A & Juniors"),
    STAFF_MEDICAL("Staff Médical", "Toutes catégories"),
    JOUEUR("Joueur", "Juniors"),
    PROSPECTEUR("Prospecteur", "Détection & Scouting");

    private final String displayName;
    private final String defaultCategory;

    Role(String displayName, String defaultCategory) {
        this.displayName = displayName;
        this.defaultCategory = defaultCategory;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDefaultCategory() {
        return defaultCategory;
    }
}

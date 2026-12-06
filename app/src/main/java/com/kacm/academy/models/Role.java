/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : Role.java
 * Description  : Énumération des 5 rôles acteurs de l'académie (Administrateur, Entraîneur, Staff Médical, Joueur, Prospecteur)
 * Responsable(s) :
 *   - ANAS BABOUIH
 */
package com.kacm.academy.models;

import java.io.Serializable;
import java.util.EnumSet;

public enum Role implements Serializable {
    ADMINISTRATOR("Administrateur du Club", "Toutes catégories (Cadets • Juniors • Équipe A)",
            EnumSet.allOf(Permission.class)),
    ENTRAINEUR("Entraîneur", "Équipe A & Juniors",
            EnumSet.of(Permission.VIEW_PLAYERS, Permission.EDIT_PLAYERS, Permission.MANAGE_TRAININGS,
                    Permission.MANAGE_MATCH_SQUADS, Permission.VIEW_TRAININGS,
                    Permission.VIEW_ATTENDANCE, Permission.TAKE_ATTENDANCE,
                    Permission.VIEW_GLOBAL_STATS)),
    STAFF_MEDICAL("Staff Médical", "Toutes catégories",
            EnumSet.of(Permission.VIEW_PLAYERS, Permission.EDIT_MEDICAL_STATUS, Permission.VIEW_ATTENDANCE,
                    Permission.VIEW_GLOBAL_STATS)),
    JOUEUR("Joueur", "Juniors",
            EnumSet.of(Permission.VIEW_TRAININGS, Permission.VIEW_OWN_PLAYER_PROFILE)),
    PROSPECTEUR("Prospecteur", "Détection & Scouting",
            EnumSet.of(Permission.VIEW_PLAYERS, Permission.VIEW_GLOBAL_STATS));

    private final String displayName;
    private final String defaultCategory;
    private final EnumSet<Permission> permissions;

    Role(String displayName, String defaultCategory, EnumSet<Permission> permissions) {
        this.displayName = displayName;
        this.defaultCategory = defaultCategory;
        this.permissions = permissions.clone();
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDefaultCategory() {
        return defaultCategory;
    }

    public boolean hasPermission(Permission permission) {
        return permission != null && permissions.contains(permission);
    }
}

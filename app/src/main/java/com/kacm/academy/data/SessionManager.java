/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : SessionManager.java
 * Description  : Gestionnaire de session singleton pour stocker l'utilisateur connecté et son rôle
 * Responsable(s) :
 *   - ANAS BABOUIH
 *   - WIAME AKOUBRI
 *   - ZAINEB NEFZAOUI
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy.data;

import com.kacm.academy.models.Role;
import com.kacm.academy.models.User;

public class SessionManager {
    private static SessionManager instance;
    private User currentUser;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public Role getCurrentRole() {
        return currentUser != null ? currentUser.getRole() : Role.ADMINISTRATOR;
    }

    public boolean hasPermission(Role... allowedRoles) {
        Role current = getCurrentRole();
        if (current == Role.ADMINISTRATOR) return true;
        for (Role r : allowedRoles) {
            if (current == r) return true;
        }
        return false;
    }

    public void logout() {
        currentUser = null;
    }
}

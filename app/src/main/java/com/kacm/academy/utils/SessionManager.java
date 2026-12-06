/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : SessionManager.java
 * Description  : Gestionnaire de session singleton sécurisé avec persistance optionnelle de session active
 * Responsable(s) :
 *   - ANAS BABOUIH
 */
package com.kacm.academy.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.kacm.academy.data.UserRepository;
import com.kacm.academy.models.Role;
import com.kacm.academy.models.Permission;
import com.kacm.academy.models.User;

public class SessionManager {
    private static final String PREFS_NAME = "kacm_session_prefs";
    private static final String KEY_CURRENT_USERNAME = "current_username";

    private static SessionManager instance;
    private User currentUser;
    private SharedPreferences prefs;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public synchronized void init(Context context) {
        if (context == null) return;
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (currentUser == null) {
            String savedUsername = prefs.getString(KEY_CURRENT_USERNAME, null);
            if (savedUsername != null && !savedUsername.isEmpty()) {
                currentUser = UserRepository.getInstance().getUserByUsername(savedUsername);
            }
        }
    }

    public synchronized void setCurrentUser(User user) {
        this.currentUser = user;
        if (prefs != null) {
            if (user != null && user.getUsername() != null) {
                prefs.edit().putString(KEY_CURRENT_USERNAME, user.getUsername()).apply();
            } else {
                prefs.edit().remove(KEY_CURRENT_USERNAME).apply();
            }
        }
    }

    public synchronized User getCurrentUser() {
        return currentUser;
    }

    public synchronized boolean isLoggedIn() {
        return currentUser != null;
    }

    public synchronized Role getCurrentRole() {
        return currentUser != null ? currentUser.getRole() : null;
    }

    public synchronized boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == Role.ADMINISTRATOR;
    }

    public synchronized boolean hasPermission(Permission permission) {
        return currentUser != null && currentUser.getRole() != null
                && currentUser.getRole().hasPermission(permission);
    }

    public synchronized boolean canAccessCategory(String targetCategory) {
        if (isAdmin()) {
            return true;
        }
        if (currentUser != null && currentUser.getRole() == Role.PROSPECTEUR) {
            return true;
        }
        if (currentUser == null || currentUser.getCategory() == null
                || targetCategory == null || targetCategory.trim().isEmpty()) {
            return false;
        }
        String assignedCategory = currentUser.getCategory().toLowerCase(java.util.Locale.ROOT);
        String target = targetCategory.toLowerCase(java.util.Locale.ROOT);
        return assignedCategory.contains("toutes") || assignedCategory.contains(target);
    }

    public synchronized boolean hasPermission(Role... allowedRoles) {
        if (currentUser == null || currentUser.getRole() == null) {
            return false;
        }
        Role current = currentUser.getRole();
        if (current == Role.ADMINISTRATOR) {
            return true;
        }
        if (allowedRoles == null) {
            return false;
        }
        for (Role r : allowedRoles) {
            if (current == r) {
                return true;
            }
        }
        return false;
    }

    public synchronized void clear() {
        currentUser = null;
        if (prefs != null) {
            prefs.edit().remove(KEY_CURRENT_USERNAME).apply();
        }
    }

    public synchronized void logout() {
        clear();
    }
}

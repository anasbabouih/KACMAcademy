/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : UserRepository.java
 * Description  : Repository pour la gestion des comptes utilisateurs et authentification hachée
 * Responsable(s) :
 *   - ANAS BABOUIH
 *   - WIAME AKOUBRI
 *   - ZAINEB NEFZAOUI
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy.data;

import com.kacm.academy.models.Role;
import com.kacm.academy.models.User;
import com.kacm.academy.utils.PasswordUtils;
import com.kacm.academy.utils.SessionManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserRepository {
    private static UserRepository instance;
    private final Map<String, User> userAccounts = new HashMap<>();

    private UserRepository() {
        seedData();
    }

    public static synchronized UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    public void seedData() {
        userAccounts.clear();
        addUserInternal(new User("admin", PasswordUtils.hashPassword("admin123"), Role.ADMINISTRATOR, Role.ADMINISTRATOR.getDefaultCategory()));
        addUserInternal(new User("entraineur", PasswordUtils.hashPassword("123456"), Role.ENTRAINEUR, Role.ENTRAINEUR.getDefaultCategory()));
        addUserInternal(new User("coach_juniors", PasswordUtils.hashPassword("coach2026"), Role.ENTRAINEUR, "Juniors"));
        addUserInternal(new User("medical", PasswordUtils.hashPassword("med123"), Role.STAFF_MEDICAL, Role.STAFF_MEDICAL.getDefaultCategory()));
        addUserInternal(new User("joueur", PasswordUtils.hashPassword("joueur123"), Role.JOUEUR, Role.JOUEUR.getDefaultCategory()));
        addUserInternal(new User("prospecteur", PasswordUtils.hashPassword("scout123"), Role.PROSPECTEUR, Role.PROSPECTEUR.getDefaultCategory()));
    }

    private void addUserInternal(User user) {
        if (user != null && user.getUsername() != null) {
            userAccounts.put(user.getUsername().toLowerCase(), user);
        }
    }

    public User authenticate(String username, String password) {
        if (username == null || password == null) return null;
        User user = userAccounts.get(username.trim().toLowerCase());
        if (user != null) {
            if (PasswordUtils.verifyPassword(password, user.getPassword())) {
                return user;
            }
        }
        return null;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(userAccounts.values());
    }

    public boolean usernameExists(String username) {
        if (username == null) return false;
        return userAccounts.containsKey(username.trim().toLowerCase());
    }

    public boolean addUser(User user) {
        if (user == null || user.getUsername() == null) return false;
        String key = user.getUsername().trim().toLowerCase();
        if (usernameExists(key)) {
            return false;
        }
        // Hachage du mot de passe si non déjà haché
        String hashedPwd = user.getPassword();
        if (!hashedPwd.startsWith("SHA-") && !isAlreadyHashed(hashedPwd)) {
            hashedPwd = PasswordUtils.hashPassword(hashedPwd);
        }
        User newUser = new User(user.getUsername().trim(), hashedPwd, user.getRole(), user.getCategory());
        userAccounts.put(key, newUser);
        return true;
    }

    private boolean isAlreadyHashed(String password) {
        // Simple heuristic or store hash
        return password.length() >= 24;
    }

    public boolean removeUser(String username) {
        if (username == null) return false;
        String key = username.trim().toLowerCase();
        // Refuser de supprimer "admin"
        if (key.equals("admin")) {
            return false;
        }
        // Refuser de supprimer l'utilisateur actuellement connecté
        User current = SessionManager.getInstance().getCurrentUser();
        if (current != null && current.getUsername().equalsIgnoreCase(key)) {
            return false;
        }
        return userAccounts.remove(key) != null;
    }
}

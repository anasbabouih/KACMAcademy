/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : UserRepository.java
 * Description  : Repository pour la gestion des comptes utilisateurs et authentification hachée
 * Responsable(s) :
 *   - ANAS BABOUIH
 */
package com.kacm.academy.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.kacm.academy.models.Role;
import com.kacm.academy.models.User;
import com.kacm.academy.utils.PasswordUtils;
import com.kacm.academy.utils.SessionManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class UserRepository {
    private static final String PREFS_NAME = "kacm_data_prefs";
    private static final String KEY_USERS = "users_json";

    private static UserRepository instance;
    private final Map<String, User> userAccounts = new LinkedHashMap<>();
    private SharedPreferences prefs;

    private UserRepository() {
        seedData();
    }

    public static synchronized UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    public synchronized void init(Context context) {
        if (context == null) return;
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (!loadFromPrefs()) {
            seedData();
        }
    }

    public synchronized void seedData() {
        userAccounts.clear();
        addUserInternal(new User("admin", PasswordUtils.hashPassword("admin123"), Role.ADMINISTRATOR, Role.ADMINISTRATOR.getDefaultCategory()));
        addUserInternal(new User("entraineur", PasswordUtils.hashPassword("123456"), Role.ENTRAINEUR, Role.ENTRAINEUR.getDefaultCategory()));
        addUserInternal(new User("coach_juniors", PasswordUtils.hashPassword("coach2026"), Role.ENTRAINEUR, "Juniors"));
        addUserInternal(new User("medical", PasswordUtils.hashPassword("med123"), Role.STAFF_MEDICAL, Role.STAFF_MEDICAL.getDefaultCategory()));
        addUserInternal(new User("joueur", PasswordUtils.hashPassword("joueur123"), Role.JOUEUR, Role.JOUEUR.getDefaultCategory()));
        addUserInternal(new User("prospecteur", PasswordUtils.hashPassword("scout123"), Role.PROSPECTEUR, Role.PROSPECTEUR.getDefaultCategory()));
        saveToPrefs();
    }

    private void addUserInternal(User user) {
        if (user != null && user.getUsername() != null) {
            userAccounts.put(normalizeKey(user.getUsername()), user);
        }
    }

    private static String normalizeKey(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    public synchronized User authenticate(String username, String password) {
        if (username == null || password == null) return null;
        User user = userAccounts.get(normalizeKey(username));
        if (user != null && PasswordUtils.verifyPassword(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    public synchronized User getUserByUsername(String username) {
        if (username == null) return null;
        return userAccounts.get(normalizeKey(username));
    }

    public synchronized List<User> getAllUsers() {
        return new ArrayList<>(userAccounts.values());
    }

    public synchronized boolean usernameExists(String username) {
        if (username == null) return false;
        return userAccounts.containsKey(normalizeKey(username));
    }

    public synchronized boolean addUser(User user) {
        if (user == null || user.getUsername() == null || user.getPassword() == null || user.getRole() == null) {
            return false;
        }
        String trimmedUsername = user.getUsername().trim();
        if (trimmedUsername.isEmpty()) {
            return false;
        }
        String key = normalizeKey(trimmedUsername);
        if (userAccounts.containsKey(key)) {
            return false;
        }
        if (user.getJoueurId() != null
                && (user.getRole() != Role.JOUEUR
                || JoueurRepository.getInstance().getJoueurById(user.getJoueurId()) == null)) {
            return false;
        }
        String rawOrHashed = user.getPassword();
        String hashedPwd = PasswordUtils.isSha256Hex(rawOrHashed)
                ? rawOrHashed.toLowerCase(Locale.ROOT)
                : PasswordUtils.hashPassword(rawOrHashed);
        String category = user.getCategory() != null ? user.getCategory() : user.getRole().getDefaultCategory();
        if (user.getJoueurId() != null && getUserByJoueurId(user.getJoueurId()) != null) {
            return false;
        }
        User newUser = new User(trimmedUsername, hashedPwd, user.getRole(), category, user.getJoueurId());
        userAccounts.put(key, newUser);
        saveToPrefs();
        return true;
    }

    public synchronized User getUserByJoueurId(String joueurId) {
        if (joueurId == null) return null;
        for (User user : userAccounts.values()) {
            if (joueurId.equals(user.getJoueurId())) {
                return user;
            }
        }
        return null;
    }

    public synchronized boolean updateUser(String username, Role role, String category,
                                           String joueurId, String newPassword) {
        if (username == null || role == null || category == null) return false;
        User user = getUserByUsername(username);
        if (user == null) return false;
        if (joueurId != null) {
            if (role != Role.JOUEUR || JoueurRepository.getInstance().getJoueurById(joueurId) == null) {
                return false;
            }
            User linkedUser = getUserByJoueurId(joueurId);
            if (linkedUser != null && linkedUser != user) {
                return false;
            }
        }
        user.setRole(role);
        user.setCategory(category);
        user.setJoueurId(joueurId);
        if (newPassword != null && !newPassword.isEmpty()) {
            user.setPassword(PasswordUtils.hashPassword(newPassword));
        }
        User currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser != null && user.getUsername().equalsIgnoreCase(currentUser.getUsername())) {
            currentUser.setRole(role);
            currentUser.setCategory(category);
            currentUser.setJoueurId(joueurId);
            if (newPassword != null && !newPassword.isEmpty()) {
                currentUser.setPassword(user.getPassword());
            }
        }
        saveToPrefs();
        return true;
    }

    public synchronized void updateCategoryForJoueur(String joueurId, String category) {
        if (joueurId == null || category == null) return;
        boolean updated = false;
        for (User user : userAccounts.values()) {
            if (joueurId.equals(user.getJoueurId()) && user.getRole() == Role.JOUEUR) {
                user.setCategory(category);
                User currentUser = SessionManager.getInstance().getCurrentUser();
                if (currentUser != null && user.getUsername().equalsIgnoreCase(currentUser.getUsername())) {
                    currentUser.setCategory(category);
                }
                updated = true;
            }
        }
        if (updated) {
            saveToPrefs();
        }
    }

    public synchronized void unlinkJoueur(String joueurId) {
        if (joueurId == null) return;
        boolean updated = false;
        for (User user : userAccounts.values()) {
            if (joueurId.equals(user.getJoueurId())) {
                user.setJoueurId(null);
                updated = true;
            }
        }
        if (updated) {
            saveToPrefs();
        }
    }

    public synchronized boolean removeUser(String username) {
        if (username == null) return false;
        String key = normalizeKey(username);
        if (key.equals("admin")) {
            return false;
        }
        User current = SessionManager.getInstance().getCurrentUser();
        if (current != null && current.getUsername() != null && normalizeKey(current.getUsername()).equals(key)) {
            return false;
        }
        boolean removed = userAccounts.remove(key) != null;
        if (removed) {
            saveToPrefs();
        }
        return removed;
    }

    private void saveToPrefs() {
        if (prefs == null) return;
        JSONArray array = new JSONArray();
        for (User user : userAccounts.values()) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("username", user.getUsername());
                obj.put("password", user.getPassword());
                obj.put("role", user.getRole().name());
                obj.put("category", user.getCategory());
                if (user.getJoueurId() != null) {
                    obj.put("joueurId", user.getJoueurId());
                }
                array.put(obj);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_USERS, array.toString()).apply();
    }

    private boolean loadFromPrefs() {
        if (prefs == null) return false;
        String json = prefs.getString(KEY_USERS, null);
        if (json == null || json.isEmpty()) return false;
        try {
            JSONArray array = new JSONArray(json);
            if (array.length() == 0) return false;
            userAccounts.clear();
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                Role role = Role.valueOf(obj.getString("role"));
                User user = new User(
                        obj.getString("username"),
                        obj.getString("password"),
                        role,
                        obj.optString("category", role.getDefaultCategory()),
                        obj.optString("joueurId", null)
                );
                addUserInternal(user);
            }
            return !userAccounts.isEmpty();
        } catch (JSONException | IllegalArgumentException e) {
            return false;
        }
    }
}

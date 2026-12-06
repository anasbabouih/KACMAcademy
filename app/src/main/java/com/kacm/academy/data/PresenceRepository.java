/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : PresenceRepository.java
 * Description  : Repository pour mémoriser l'état des présences validées par joueur
 * Responsable(s) :
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.kacm.academy.models.Joueur;

import org.json.JSONArray;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PresenceRepository {
    private static final String PREFS_NAME = "kacm_data_prefs";
    private static final String KEY_PRESENT_IDS = "present_joueur_ids_json";
    private static final String KEY_INITIALIZED = "presences_saved";

    private static PresenceRepository instance;
    private final Set<String> presentJoueurIds = new HashSet<>();
    private boolean hasSavedSheet = false;
    private SharedPreferences prefs;

    private PresenceRepository() {}

    public static synchronized PresenceRepository getInstance() {
        if (instance == null) {
            instance = new PresenceRepository();
        }
        return instance;
    }

    public synchronized void init(Context context) {
        if (context == null) return;
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadFromPrefs();
    }

    public synchronized boolean isPresent(Joueur joueur) {
        if (joueur == null || joueur.getId() == null) return false;
        if (!hasSavedSheet) {
            return "Apte".equalsIgnoreCase(joueur.getStatusMedical());
        }
        return presentJoueurIds.contains(joueur.getId());
    }

    public synchronized void savePresences(List<String> presentIds) {
        presentJoueurIds.clear();
        if (presentIds != null) {
            presentJoueurIds.addAll(presentIds);
        }
        hasSavedSheet = true;
        saveToPrefs();
    }

    public synchronized void reset() {
        presentJoueurIds.clear();
        hasSavedSheet = false;
        if (prefs != null) {
            prefs.edit().remove(KEY_PRESENT_IDS).putBoolean(KEY_INITIALIZED, false).apply();
        }
    }

    private void saveToPrefs() {
        if (prefs == null) return;
        JSONArray array = new JSONArray();
        for (String id : presentJoueurIds) {
            array.put(id);
        }
        prefs.edit()
                .putString(KEY_PRESENT_IDS, array.toString())
                .putBoolean(KEY_INITIALIZED, true)
                .apply();
    }

    private void loadFromPrefs() {
        if (prefs == null) return;
        hasSavedSheet = prefs.getBoolean(KEY_INITIALIZED, false);
        if (!hasSavedSheet) return;
        String json = prefs.getString(KEY_PRESENT_IDS, null);
        if (json == null) return;
        try {
            JSONArray array = new JSONArray(json);
            presentJoueurIds.clear();
            for (int i = 0; i < array.length(); i++) {
                presentJoueurIds.add(array.getString(i));
            }
        } catch (Exception ignored) {
        }
    }
}

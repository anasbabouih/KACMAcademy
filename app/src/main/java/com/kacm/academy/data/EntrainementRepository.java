/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : EntrainementRepository.java
 * Description  : Repository pour la gestion des entraînements et matchs avec persistance
 * Responsable(s) :
 *   - ZAINEB NEFZAOUI
 */
package com.kacm.academy.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.kacm.academy.models.Entrainement;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class EntrainementRepository {
    private static final String PREFS_NAME = "kacm_data_prefs";
    private static final String KEY_ENTRAINEMENTS = "entrainements_json";

    private static EntrainementRepository instance;
    private final List<Entrainement> entrainements = new ArrayList<>();
    private SharedPreferences prefs;

    private EntrainementRepository() {
        seedData();
    }

    public static synchronized EntrainementRepository getInstance() {
        if (instance == null) {
            instance = new EntrainementRepository();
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
        entrainements.clear();
        entrainements.add(new Entrainement("1", "Match J1 : KACM vs Raja CA", "15/06/2026", "16:00", "Équipe A", true));
        entrainements.add(new Entrainement("2", "Match J2 : KACM vs Wydad AC", "22/06/2026", "15:00", "Juniors", true));
        entrainements.add(new Entrainement("3", "Séance Tactique : Placement Défensif", "18/06/2026", "10:00", "Cadets", false));
        entrainements.add(new Entrainement("4", "Entraînement Physique : Récupération", "19/06/2026", "09:30", "Équipe A", false));
        saveToPrefs();
    }

    public synchronized List<Entrainement> getEntrainements() {
        return new ArrayList<>(entrainements);
    }

    public synchronized Entrainement getEntrainementById(String id) {
        if (id == null) return null;
        for (Entrainement e : entrainements) {
            if (id.equals(e.getId())) {
                return e;
            }
        }
        return null;
    }

    public synchronized void addEntrainement(Entrainement entrainement) {
        if (entrainement != null) {
            entrainements.add(entrainement);
            saveToPrefs();
        }
    }

    public synchronized void updateEntrainement(Entrainement updated) {
        if (updated == null || updated.getId() == null) return;
        for (int i = 0; i < entrainements.size(); i++) {
            if (entrainements.get(i).getId().equals(updated.getId())) {
                entrainements.set(i, updated);
                saveToPrefs();
                break;
            }
        }
    }

    public void removeEntrainement(String id) {
        if (id == null) return;
        boolean removed;
        synchronized (this) {
            removed = entrainements.removeIf(e -> id.equals(e.getId()));
            if (removed) {
                saveToPrefs();
            }
        }
        if (removed) {
            MatchSquadRepository.getInstance().removePlan(id);
        }
    }

    private void saveToPrefs() {
        if (prefs == null) return;
        JSONArray array = new JSONArray();
        for (Entrainement e : entrainements) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("id", e.getId());
                obj.put("titre", e.getTitre());
                obj.put("date", e.getDate());
                obj.put("heure", e.getHeure());
                obj.put("categorie", e.getCategorie());
                obj.put("urgent", e.isUrgent());
                array.put(obj);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_ENTRAINEMENTS, array.toString()).apply();
    }

    private boolean loadFromPrefs() {
        if (prefs == null) return false;
        String json = prefs.getString(KEY_ENTRAINEMENTS, null);
        if (json == null || json.isEmpty()) return false;
        try {
            JSONArray array = new JSONArray(json);
            if (array.length() == 0) return false;
            entrainements.clear();
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                entrainements.add(new Entrainement(
                        obj.getString("id"),
                        obj.getString("titre"),
                        obj.getString("date"),
                        obj.getString("heure"),
                        obj.getString("categorie"),
                        obj.getBoolean("urgent")
                ));
            }
            return !entrainements.isEmpty();
        } catch (JSONException e) {
            return false;
        }
    }
}

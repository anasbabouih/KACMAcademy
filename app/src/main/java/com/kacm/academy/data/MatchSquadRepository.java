/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : MatchSquadRepository.java
 * Description  : Persistance et validation des compositions de match
 * Responsable(s) :
 *   - ZAINEB NEFZAOUI
 */
package com.kacm.academy.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.kacm.academy.models.Entrainement;
import com.kacm.academy.models.Joueur;
import com.kacm.academy.models.MatchSquadPlan;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MatchSquadRepository {
    private static final String PREFS_NAME = "kacm_data_prefs";
    private static final String KEY_MATCH_SQUADS = "match_squads_json";

    private static MatchSquadRepository instance;
    private final List<MatchSquadPlan> plans = new ArrayList<>();
    private SharedPreferences prefs;

    private MatchSquadRepository() {}

    public static synchronized MatchSquadRepository getInstance() {
        if (instance == null) {
            instance = new MatchSquadRepository();
        }
        return instance;
    }

    public synchronized void init(Context context) {
        if (context == null) return;
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadFromPrefs();
    }

    public synchronized MatchSquadPlan getPlan(String entrainementId) {
        if (entrainementId == null) return null;
        for (MatchSquadPlan plan : plans) {
            if (entrainementId.equals(plan.getEntrainementId())) {
                return plan;
            }
        }
        return null;
    }

    public synchronized boolean savePlan(MatchSquadPlan plan) {
        if (!isValidPlan(plan)) return false;
        MatchSquadPlan existing = getPlan(plan.getEntrainementId());
        if (existing == null) {
            plans.add(plan);
        } else {
            plans.set(plans.indexOf(existing), plan);
        }
        saveToPrefs();
        return true;
    }

    public synchronized void removePlan(String entrainementId) {
        if (entrainementId == null) return;
        if (plans.removeIf(plan -> entrainementId.equals(plan.getEntrainementId()))) {
            saveToPrefs();
        }
    }

    private boolean isValidPlan(MatchSquadPlan plan) {
        if (plan == null || plan.getEntrainementId() == null
                || !plan.hasValidSquadCounts()) {
            return false;
        }
        Entrainement match = EntrainementRepository.getInstance()
                .getEntrainementById(plan.getEntrainementId());
        if (match == null || match.getTitre() == null
                || !match.getTitre().toLowerCase(java.util.Locale.ROOT).contains("match")) {
            return false;
        }
        Set<String> selectedIds = new HashSet<>();
        for (String id : plan.getStartingPlayerIds()) {
            Joueur player = id != null ? JoueurRepository.getInstance().getJoueurById(id) : null;
            if (player == null || !selectedIds.add(id) || !matchesCategory(player, match)) {
                return false;
            }
        }
        for (String id : plan.getSubstitutePlayerIds()) {
            Joueur player = id != null ? JoueurRepository.getInstance().getJoueurById(id) : null;
            if (player == null || !selectedIds.add(id) || !matchesCategory(player, match)) {
                return false;
            }
        }
        return true;
    }

    private boolean matchesCategory(Joueur joueur, Entrainement match) {
        return "Toutes catégories".equalsIgnoreCase(match.getCategorie())
                || (match.getCategorie() != null && joueur.getCategorie() != null
                && match.getCategorie().equalsIgnoreCase(joueur.getCategorie()));
    }

    private void saveToPrefs() {
        if (prefs == null) return;
        JSONArray array = new JSONArray();
        for (MatchSquadPlan plan : plans) {
            JSONObject item = new JSONObject();
            try {
                item.put("entrainementId", plan.getEntrainementId());
                item.put("startingPlayerIds", toJson(plan.getStartingPlayerIds()));
                item.put("substitutePlayerIds", toJson(plan.getSubstitutePlayerIds()));
                array.put(item);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_MATCH_SQUADS, array.toString()).apply();
    }

    private JSONArray toJson(List<String> ids) {
        JSONArray array = new JSONArray();
        for (String id : ids) {
            array.put(id);
        }
        return array;
    }

    private void loadFromPrefs() {
        if (prefs == null) return;
        String json = prefs.getString(KEY_MATCH_SQUADS, null);
        if (json == null || json.isEmpty()) return;
        try {
            JSONArray array = new JSONArray(json);
            plans.clear();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                MatchSquadPlan plan = new MatchSquadPlan(
                        item.getString("entrainementId"),
                        readIds(item.getJSONArray("startingPlayerIds")),
                        readIds(item.getJSONArray("substitutePlayerIds"))
                );
                if (isValidPlan(plan)) {
                    plans.add(plan);
                }
            }
        } catch (JSONException e) {
            plans.clear();
        }
    }

    private List<String> readIds(JSONArray array) throws JSONException {
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            ids.add(array.getString(i));
        }
        return ids;
    }
}

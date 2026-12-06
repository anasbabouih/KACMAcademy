/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : JoueurRepository.java
 * Description  : Repository enrichi pour la gestion des effectifs de l'académie (recherche, filtrage, persistance)
 * Responsable(s) :
 *   - WIAME AKOUBRI
 */
package com.kacm.academy.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.kacm.academy.models.Joueur;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class JoueurRepository {
    private static final String PREFS_NAME = "kacm_data_prefs";
    private static final String KEY_JOUEURS = "joueurs_json";

    private static JoueurRepository instance;
    private final List<Joueur> joueurs = new ArrayList<>();
    private SharedPreferences prefs;

    private JoueurRepository() {
        seedData();
    }

    public static synchronized JoueurRepository getInstance() {
        if (instance == null) {
            instance = new JoueurRepository();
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
        joueurs.clear();
        // Équipe A (8 joueurs)
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "El Idrissi", "Mehdi", "Attaquant", 22, "Équipe A", 22, 12, "Apte", "Droitier"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Amrani", "Bilal", "Gardien", 25, "Équipe A", 24, 0, "Apte", "Droitier"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Tazi", "Hamza", "Défenseur", 23, "Équipe A", 20, 2, "En rééducation", "Gaucher"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Chraibi", "Othmane", "Milieu", 21, "Équipe A", 19, 4, "Apte", "Droitier"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Alaoui", "Anas", "Attaquant", 20, "Équipe A", 16, 6, "Apte", "Gaucher"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Kabbaj", "Yassine", "Défenseur", 24, "Équipe A", 21, 1, "Apte", "Droitier"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Berrada", "Taha", "Milieu", 22, "Équipe A", 18, 3, "Apte", "Droitier"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Zohair", "Reda", "Gardien", 26, "Équipe A", 2, 0, "Apte", "Droitier"));

        // Juniors (6 joueurs)
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Benjelloun", "Youssef", "Milieu", 18, "Juniors", 15, 5, "Apte", "Droitier"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Kadiri", "Ayman", "Attaquant", 18, "Juniors", 14, 8, "Apte", "Gaucher"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Essaid", "Marwane", "Défenseur", 19, "Juniors", 16, 0, "Apte", "Droitier"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Lamrani", "Ayoub", "Milieu", 17, "Juniors", 12, 2, "En rééducation", "Droitier"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Sbai", "Zakaria", "Gardien", 18, "Juniors", 15, 0, "Apte", "Droitier"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Fassi", "Hamza", "Attaquant", 18, "Juniors", 13, 4, "Apte", "Gaucher"));

        // Cadets (5 joueurs)
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Bennani", "Adam", "Attaquant", 16, "Cadets", 12, 7, "Apte", "Droitier"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Drissi", "Rayane", "Milieu", 16, "Cadets", 11, 3, "Apte", "Droitier"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Jabri", "Sami", "Défenseur", 15, "Cadets", 10, 1, "Apte", "Gaucher"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Mansouri", "Nizar", "Gardien", 16, "Cadets", 12, 0, "Apte", "Droitier"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Tlemçani", "Ilyas", "Attaquant", 15, "Cadets", 9, 5, "Apte", "Droitier"));
        saveToPrefs();
    }

    public synchronized List<Joueur> getJoueurs() {
        return new ArrayList<>(joueurs);
    }

    public synchronized List<Joueur> getJoueursByCategorie(String categorie) {
        return filterJoueurs(categorie, null);
    }

    public synchronized Joueur getJoueurByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);
        if (normalizedEmail.isEmpty()) return null;
        for (Joueur joueur : joueurs) {
            if (normalizedEmail.equals(normalizeEmail(joueur.getEmail()))) {
                return joueur;
            }
        }
        return null;
    }

    public synchronized boolean emailInUse(String email, String exceptJoueurId) {
        String normalizedEmail = normalizeEmail(email);
        if (normalizedEmail.isEmpty()) return false;
        for (Joueur joueur : joueurs) {
            if (normalizedEmail.equals(normalizeEmail(joueur.getEmail()))
                    && (exceptJoueurId == null || !exceptJoueurId.equals(joueur.getId()))) {
                return true;
            }
        }
        return false;
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public synchronized List<Joueur> filterJoueurs(String categorie, String query) {
        boolean allCategories = (categorie == null || categorie.isEmpty() || categorie.equals("Toutes"));
        String normalizedQuery = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        boolean hasQuery = !normalizedQuery.isEmpty();

        List<Joueur> filtered = new ArrayList<>();
        for (Joueur j : joueurs) {
            boolean matchesCategory = allCategories || j.getCategorie().equalsIgnoreCase(categorie);
            if (!matchesCategory) continue;

            if (!hasQuery) {
                filtered.add(j);
            } else {
                String fullName = j.getFullName().toLowerCase(Locale.ROOT);
                String reverseName = (j.getNom() + " " + j.getPrenom()).toLowerCase(Locale.ROOT);
                String poste = j.getPoste() != null ? j.getPoste().toLowerCase(Locale.ROOT) : "";
                if (fullName.contains(normalizedQuery)
                        || reverseName.contains(normalizedQuery)
                        || poste.contains(normalizedQuery)) {
                    filtered.add(j);
                }
            }
        }
        return filtered;
    }

    public synchronized boolean addJoueur(Joueur joueur) {
        if (joueur == null || emailInUse(joueur.getEmail(), null)) {
            return false;
        }
        joueurs.add(joueur);
        saveToPrefs();
        return true;
    }

    public synchronized void updateJoueur(Joueur updated) {
        if (updated == null || updated.getId() == null) return;
        for (int i = 0; i < joueurs.size(); i++) {
            if (joueurs.get(i).getId().equals(updated.getId())) {
                joueurs.set(i, updated);
                saveToPrefs();
                break;
            }
        }
    }

    public synchronized void removeJoueur(String id) {
        if (id == null) return;
        if (joueurs.removeIf(j -> id.equals(j.getId()))) {
            saveToPrefs();
            UserRepository.getInstance().unlinkJoueur(id);
        }
    }

    public synchronized Joueur getJoueurById(String id) {
        if (id == null) return null;
        for (Joueur j : joueurs) {
            if (id.equals(j.getId())) {
                return j;
            }
        }
        return null;
    }

    private void saveToPrefs() {
        if (prefs == null) return;
        JSONArray array = new JSONArray();
        for (Joueur j : joueurs) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("id", j.getId());
                obj.put("nom", j.getNom());
                obj.put("prenom", j.getPrenom());
                obj.put("poste", j.getPoste());
                obj.put("age", j.getAge());
                obj.put("categorie", j.getCategorie());
                obj.put("matchJoues", j.getMatchJoues());
                obj.put("butsMarques", j.getButsMarques());
                obj.put("statusMedical", j.getStatusMedical());
                obj.put("piedFort", j.getPiedFort());
                if (j.getEmail() != null) {
                    obj.put("email", j.getEmail());
                }
                array.put(obj);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_JOUEURS, array.toString()).apply();
    }

    private boolean loadFromPrefs() {
        if (prefs == null) return false;
        String json = prefs.getString(KEY_JOUEURS, null);
        if (json == null || json.isEmpty()) return false;
        try {
            JSONArray array = new JSONArray(json);
            if (array.length() == 0) return false;
            joueurs.clear();
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                joueurs.add(new Joueur(
                        obj.getString("id"),
                        obj.getString("nom"),
                        obj.getString("prenom"),
                        obj.getString("poste"),
                        obj.getInt("age"),
                        obj.getString("categorie"),
                        obj.getInt("matchJoues"),
                        obj.getInt("butsMarques"),
                        obj.getString("statusMedical"),
                        obj.optString("piedFort", "Droitier"),
                        obj.optString("email", null)
                ));
            }
            return !joueurs.isEmpty();
        } catch (JSONException e) {
            return false;
        }
    }
}

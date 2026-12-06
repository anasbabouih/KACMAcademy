/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : PaiementRepository.java
 * Description  : Repository pour la gestion des cotisations et paiements des joueurs (F9)
 * Responsable(s) :
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.kacm.academy.models.Joueur;
import com.kacm.academy.models.Paiement;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PaiementRepository {
    private static final String PREFS_NAME = "kacm_data_prefs";
    private static final String KEY_PAIEMENTS = "paiements_json";

    private static PaiementRepository instance;
    private final List<Paiement> paiements = new ArrayList<>();
    private SharedPreferences prefs;

    private PaiementRepository() {
        seedData();
    }

    public static synchronized PaiementRepository getInstance() {
        if (instance == null) {
            instance = new PaiementRepository();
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
        paiements.clear();
        addSeedPayment("Mehdi El Idrissi", "Équipe A", 500, true);
        addSeedPayment("Bilal Amrani", "Équipe A", 500, true);
        addSeedPayment("Hamza Tazi", "Équipe A", 500, false);
        addSeedPayment("Othmane Chraibi", "Équipe A", 500, true);
        addSeedPayment("Youssef Benjelloun", "Juniors", 350, true);
        addSeedPayment("Ayman Kadiri", "Juniors", 350, false);
        addSeedPayment("Adam Bennani", "Cadets", 300, true);
        addSeedPayment("Rayane Drissi", "Cadets", 300, false);
        saveToPrefs();
    }

    private void addSeedPayment(String playerName, String category, int amount, boolean paid) {
        Joueur joueur = findUniqueLegacyMatch(playerName, category);
        paiements.add(new Paiement(UUID.randomUUID().toString(),
                joueur != null ? joueur.getId() : null, playerName, category, "Juin 2026", amount, paid));
    }

    public synchronized List<Paiement> getPaiements() {
        syncPlayerDetails();
        return new ArrayList<>(paiements);
    }

    public synchronized List<Paiement> getPaiementsByPlayerId(String joueurId) {
        syncPlayerDetails();
        List<Paiement> result = new ArrayList<>();
        for (Paiement paiement : paiements) {
            if (joueurId != null && joueurId.equals(paiement.getJoueurId())) {
                result.add(paiement);
            }
        }
        return result;
    }

    public synchronized List<Paiement> getPaiementsFiltered(String statusFilter) {
        syncPlayerDetails();
        if (statusFilter == null || statusFilter.equals("Tous")) {
            return getPaiements();
        }
        boolean wantPaid = statusFilter.equalsIgnoreCase("Payées");
        List<Paiement> result = new ArrayList<>();
        for (Paiement p : paiements) {
            if (p.isPaye() == wantPaid) {
                result.add(p);
            }
        }
        return result;
    }

    public synchronized void addPaiement(Paiement paiement) {
        if (paiement != null && paiement.getJoueurId() != null) {
            paiements.add(paiement);
            saveToPrefs();
        }
    }

    public synchronized void toggleStatut(String id) {
        if (id == null) return;
        for (Paiement p : paiements) {
            if (id.equals(p.getId())) {
                p.setPaye(!p.isPaye());
                saveToPrefs();
                break;
            }
        }
    }

    public synchronized void removePaiement(String id) {
        if (id == null) return;
        if (paiements.removeIf(p -> id.equals(p.getId()))) {
            saveToPrefs();
        }
    }

    public synchronized int getTotalEncaisseMad() {
        syncPlayerDetails();
        int total = 0;
        for (Paiement p : paiements) {
            if (p.isPaye()) {
                total += p.getMontantMad();
            }
        }
        return total;
    }

    public synchronized int getTotalEnAttenteMad() {
        syncPlayerDetails();
        int total = 0;
        for (Paiement p : paiements) {
            if (!p.isPaye()) {
                total += p.getMontantMad();
            }
        }
        return total;
    }

    private void saveToPrefs() {
        if (prefs == null) return;
        JSONArray array = new JSONArray();
        for (Paiement p : paiements) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("id", p.getId());
                if (p.getJoueurId() != null) {
                    obj.put("joueurId", p.getJoueurId());
                }
                obj.put("joueurNom", p.getJoueurNom());
                obj.put("categorie", p.getCategorie());
                obj.put("periode", p.getPeriode());
                obj.put("montantMad", p.getMontantMad());
                obj.put("paye", p.isPaye());
                array.put(obj);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_PAIEMENTS, array.toString()).apply();
    }

    private boolean loadFromPrefs() {
        if (prefs == null) return false;
        String json = prefs.getString(KEY_PAIEMENTS, null);
        if (json == null || json.isEmpty()) return false;
        try {
            JSONArray array = new JSONArray(json);
            if (array.length() == 0) return false;
            paiements.clear();
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                paiements.add(new Paiement(
                        obj.getString("id"),
                        obj.optString("joueurId", null),
                        obj.getString("joueurNom"),
                        obj.getString("categorie"),
                        obj.getString("periode"),
                        obj.getInt("montantMad"),
                        obj.getBoolean("paye")
                ));
            }
            if (paiements.isEmpty()) return false;
            syncPlayerDetails();
            saveToPrefs();
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    private void syncPlayerDetails() {
        boolean updated = false;
        JoueurRepository joueurRepository = JoueurRepository.getInstance();
        for (Paiement paiement : paiements) {
            Joueur joueur = paiement.getJoueurId() != null
                    ? joueurRepository.getJoueurById(paiement.getJoueurId())
                    : findUniqueLegacyMatch(paiement.getJoueurNom(), paiement.getCategorie());
            if (joueur != null) {
                if (!joueur.getId().equals(paiement.getJoueurId())) {
                    paiement.setJoueurId(joueur.getId());
                    updated = true;
                }
                if (!joueur.getFullName().equals(paiement.getJoueurNom())) {
                    paiement.setJoueurNom(joueur.getFullName());
                    updated = true;
                }
                if (!joueur.getCategorie().equals(paiement.getCategorie())) {
                    paiement.setCategorie(joueur.getCategorie());
                    updated = true;
                }
            }
        }
        if (updated) {
            saveToPrefs();
        }
    }

    private Joueur findUniqueLegacyMatch(String playerName, String category) {
        Joueur match = null;
        String normalizedName = playerName != null ? playerName.trim() : "";
        for (Joueur joueur : JoueurRepository.getInstance().getJoueurs()) {
            if (normalizedName.equalsIgnoreCase(joueur.getFullName())
                    && (category == null || category.equalsIgnoreCase(joueur.getCategorie()))) {
                if (match != null) {
                    return null;
                }
                match = joueur;
            }
        }
        return match;
    }
}

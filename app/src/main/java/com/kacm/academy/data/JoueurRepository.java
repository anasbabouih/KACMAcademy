/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : JoueurRepository.java
 * Description  : Repository enrichi pour la gestion des effectifs de l'académie (15+ joueurs)
 * Responsable(s) :
 *   - ANAS BABOUIH
 *   - WIAME AKOUBRI
 *   - ZAINEB NEFZAOUI
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy.data;

import com.kacm.academy.models.Joueur;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class JoueurRepository {
    private static JoueurRepository instance;
    private final List<Joueur> joueurs = new ArrayList<>();

    private JoueurRepository() {
        seedData();
    }

    public static synchronized JoueurRepository getInstance() {
        if (instance == null) {
            instance = new JoueurRepository();
        }
        return instance;
    }

    public void seedData() {
        joueurs.clear();
        // Équipe A (8 joueurs)
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "El Idrissi", "Mehdi", "Attaquant", 22, "Équipe A", 22, 12, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Amrani", "Bilal", "Gardien", 25, "Équipe A", 24, 0, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Tazi", "Hamza", "Défenseur", 23, "Équipe A", 20, 2, "En rééducation"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Chraibi", "Othmane", "Milieu", 21, "Équipe A", 19, 4, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Alaoui", "Anas", "Attaquant", 20, "Équipe A", 16, 6, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Kabbaj", "Yassine", "Défenseur", 24, "Équipe A", 21, 1, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Berrada", "Taha", "Milieu", 22, "Équipe A", 18, 3, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Zohair", "Reda", "Gardien", 26, "Équipe A", 2, 0, "Apte"));

        // Juniors (6 joueurs)
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Benjelloun", "Youssef", "Milieu", 18, "Juniors", 15, 5, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Kadiri", "Ayman", "Attaquant", 18, "Juniors", 14, 8, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Essaid", "Marwane", "Défenseur", 19, "Juniors", 16, 0, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Lamrani", "Ayoub", "Milieu", 17, "Juniors", 12, 2, "En rééducation"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Sbai", "Zakaria", "Gardien", 18, "Juniors", 15, 0, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Fassi", "Hamza", "Attaquant", 18, "Juniors", 13, 4, "Apte"));

        // Cadets (5 joueurs)
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Bennani", "Adam", "Attaquant", 16, "Cadets", 12, 7, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Drissi", "Rayane", "Milieu", 16, "Cadets", 11, 3, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Jabri", "Sami", "Défenseur", 15, "Cadets", 10, 1, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Mansouri", "Nizar", "Gardien", 16, "Cadets", 12, 0, "Apte"));
        joueurs.add(new Joueur(UUID.randomUUID().toString(), "Tlemçani", "Ilyas", "Attaquant", 15, "Cadets", 9, 5, "Apte"));
    }

    public List<Joueur> getJoueurs() {
        return new ArrayList<>(joueurs);
    }

    public List<Joueur> getJoueursByCategorie(String categorie) {
        if (categorie == null || categorie.equals("Toutes")) {
            return getJoueurs();
        }
        List<Joueur> filtered = new ArrayList<>();
        for (Joueur j : joueurs) {
            if (j.getCategorie().equalsIgnoreCase(categorie)) {
                filtered.add(j);
            }
        }
        return filtered;
    }

    public void addJoueur(Joueur joueur) {
        if (joueur != null) {
            joueurs.add(joueur);
        }
    }

    public void updateJoueur(Joueur updated) {
        if (updated == null) return;
        for (int i = 0; i < joueurs.size(); i++) {
            if (joueurs.get(i).getId().equals(updated.getId())) {
                joueurs.set(i, updated);
                break;
            }
        }
    }

    public void removeJoueur(String id) {
        joueurs.removeIf(j -> j.getId().equals(id));
    }

    public Joueur getJoueurById(String id) {
        for (Joueur j : joueurs) {
            if (j.getId().equals(id)) {
                return j;
            }
        }
        return null;
    }
}

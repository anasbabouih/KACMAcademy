/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : EntrainementRepository.java
 * Description  : Repository pour la gestion des entraînements et matchs
 * Responsable(s) :
 *   - ANAS BABOUIH
 *   - WIAME AKOUBRI
 *   - ZAINEB NEFZAOUI
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy.data;

import com.kacm.academy.models.Entrainement;

import java.util.ArrayList;
import java.util.List;

public class EntrainementRepository {
    private static EntrainementRepository instance;
    private final List<Entrainement> entrainements = new ArrayList<>();

    private EntrainementRepository() {
        seedData();
    }

    public static synchronized EntrainementRepository getInstance() {
        if (instance == null) {
            instance = new EntrainementRepository();
        }
        return instance;
    }

    public void seedData() {
        entrainements.clear();
        entrainements.add(new Entrainement("1", "Match J1 : KACM vs Raja CA", "15/06/2026", "16:00", "Équipe A", true));
        entrainements.add(new Entrainement("2", "Match J2 : KACM vs Wydad AC", "22/06/2026", "15:00", "Juniors", true));
        entrainements.add(new Entrainement("3", "Séance Tactique : Placement Défensif", "18/06/2026", "10:00", "Cadets", false));
        entrainements.add(new Entrainement("4", "Entraînement Physique : Récupération", "19/06/2026", "09:30", "Équipe A", false));
    }

    public List<Entrainement> getEntrainements() {
        return new ArrayList<>(entrainements);
    }

    public void addEntrainement(Entrainement entrainement) {
        if (entrainement != null) {
            entrainements.add(entrainement);
        }
    }

    public void removeEntrainement(String id) {
        entrainements.removeIf(e -> e.getId().equals(id));
    }
}

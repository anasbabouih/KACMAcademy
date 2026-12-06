/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : MatchSquadPlan.java
 * Description  : Modèle des titulaires et remplaçants associés à un match
 * Responsable(s) :
 *   - ZAINEB NEFZAOUI
 */
package com.kacm.academy.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MatchSquadPlan implements Serializable {
    public static final int STARTING_PLAYER_COUNT = 11;
    public static final int SUBSTITUTE_COUNT = 5;

    private final String entrainementId;
    private final List<String> startingPlayerIds;
    private final List<String> substitutePlayerIds;

    public MatchSquadPlan(String entrainementId, List<String> startingPlayerIds,
                          List<String> substitutePlayerIds) {
        this.entrainementId = entrainementId;
        this.startingPlayerIds = startingPlayerIds != null
                ? new ArrayList<>(startingPlayerIds) : new ArrayList<>();
        this.substitutePlayerIds = substitutePlayerIds != null
                ? new ArrayList<>(substitutePlayerIds) : new ArrayList<>();
    }

    public String getEntrainementId() {
        return entrainementId;
    }

    public List<String> getStartingPlayerIds() {
        return Collections.unmodifiableList(startingPlayerIds);
    }

    public List<String> getSubstitutePlayerIds() {
        return Collections.unmodifiableList(substitutePlayerIds);
    }

    public boolean hasValidSquadCounts() {
        return startingPlayerIds.size() == STARTING_PLAYER_COUNT
                && substitutePlayerIds.size() == SUBSTITUTE_COUNT;
    }
}

/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : MatchSquadActivity.java
 * Description  : Planification et modification des titulaires et remplaçants d'un match
 * Responsable(s) :
 *   - ZAINEB NEFZAOUI
 */
package com.kacm.academy;

import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.kacm.academy.data.EntrainementRepository;
import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.data.MatchSquadRepository;
import com.kacm.academy.models.Constants;
import com.kacm.academy.models.Entrainement;
import com.kacm.academy.models.Joueur;
import com.kacm.academy.models.MatchSquadPlan;
import com.kacm.academy.models.Permission;
import com.kacm.academy.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class MatchSquadActivity extends BaseActivity {
    private Spinner spinnerMatches;
    private TextView tvNoMatches;
    private TextView tvStartingCount;
    private TextView tvSubstituteCount;
    private ListView listAvailable;
    private ListView listStarting;
    private ListView listSubstitutes;

    private final List<Entrainement> matches = new ArrayList<>();
    private final List<Joueur> eligiblePlayers = new ArrayList<>();
    private final List<Joueur> availablePlayers = new ArrayList<>();
    private final List<Joueur> startingPlayers = new ArrayList<>();
    private final List<Joueur> substitutePlayers = new ArrayList<>();
    private ArrayAdapter<String> availableAdapter;
    private ArrayAdapter<String> startingAdapter;
    private ArrayAdapter<String> substituteAdapter;
    private Entrainement selectedMatch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_squad);

        if (!requirePermission(Permission.MANAGE_MATCH_SQUADS)) {
            return;
        }

        applyEdgeToEdgePadding(R.id.mainMatchSquad);
        setupToolbar(getString(R.string.title_match_squad), getString(R.string.subtitle_match_squad), true);

        spinnerMatches = findViewById(R.id.spinnerSquadMatch);
        tvNoMatches = findViewById(R.id.tvNoSquadMatches);
        tvStartingCount = findViewById(R.id.tvStartingCount);
        tvSubstituteCount = findViewById(R.id.tvSubstituteCount);
        listAvailable = findViewById(R.id.listAvailablePlayers);
        listStarting = findViewById(R.id.listStartingPlayers);
        listSubstitutes = findViewById(R.id.listSubstitutePlayers);

        availableAdapter = createAdapter();
        startingAdapter = createAdapter();
        substituteAdapter = createAdapter();
        listAvailable.setAdapter(availableAdapter);
        listStarting.setAdapter(startingAdapter);
        listSubstitutes.setAdapter(substituteAdapter);
        listAvailable.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        listStarting.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        listSubstitutes.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        findViewById(R.id.btnAddStartingPlayers).setOnClickListener(v ->
                addSelectedPlayers(listAvailable, startingPlayers, substitutePlayers,
                        MatchSquadPlan.STARTING_PLAYER_COUNT));
        findViewById(R.id.btnAddSubstitutePlayers).setOnClickListener(v ->
                addSelectedPlayers(listAvailable, substitutePlayers, startingPlayers,
                        MatchSquadPlan.SUBSTITUTE_COUNT));
        findViewById(R.id.btnRemoveStartingPlayers).setOnClickListener(v ->
                removeSelectedPlayers(listStarting, startingPlayers));
        findViewById(R.id.btnRemoveSubstitutePlayers).setOnClickListener(v ->
                removeSelectedPlayers(listSubstitutes, substitutePlayers));
        findViewById(R.id.btnSaveMatchSquad).setOnClickListener(v -> savePlan());

        spinnerMatches.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                selectedMatch = position >= 0 && position < matches.size() ? matches.get(position) : null;
                loadSelectedMatch();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                selectedMatch = null;
                clearSquad();
                eligiblePlayers.clear();
                availablePlayers.clear();
                refreshLists();
            }
        });
        loadMatches();
    }

    private ArrayAdapter<String> createAdapter() {
        return new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice,
                new ArrayList<>());
    }

    private void loadMatches() {
        String requestedMatchId = getIntent().getStringExtra(Constants.EXTRA_ENTRAINEMENT_ID);
        matches.clear();
        List<String> labels = new ArrayList<>();
        for (Entrainement match : EntrainementRepository.getInstance().getEntrainements()) {
            if (match.getTitre() != null
                    && match.getTitre().toLowerCase(java.util.Locale.ROOT).contains("match")
                    && SessionManager.getInstance().canAccessCategory(match.getCategorie())) {
                matches.add(match);
                labels.add(getString(R.string.match_squad_match_label, match.getTitre(),
                        match.getDate(), match.getCategorie()));
            }
        }
        ArrayAdapter<String> matchAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, labels);
        matchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMatches.setAdapter(matchAdapter);

        boolean hasMatches = !matches.isEmpty();
        tvNoMatches.setVisibility(hasMatches ? View.GONE : View.VISIBLE);
        findViewById(R.id.squadPlannerContent).setVisibility(hasMatches ? View.VISIBLE : View.GONE);
        if (!hasMatches) {
            return;
        }
        if (requestedMatchId != null) {
            for (int i = 0; i < matches.size(); i++) {
                if (requestedMatchId.equals(matches.get(i).getId())) {
                    spinnerMatches.setSelection(i);
                    break;
                }
            }
        }
    }

    private void loadSelectedMatch() {
        clearSquad();
        eligiblePlayers.clear();
        availablePlayers.clear();
        if (selectedMatch == null) {
            refreshLists();
            return;
        }

        for (Joueur joueur : JoueurRepository.getInstance().getJoueurs()) {
            boolean matchCategory = "Toutes catégories".equalsIgnoreCase(selectedMatch.getCategorie())
                    || selectedMatch.getCategorie().equalsIgnoreCase(joueur.getCategorie());
            if (matchCategory && SessionManager.getInstance().canAccessCategory(joueur.getCategorie())) {
                eligiblePlayers.add(joueur);
            }
        }

        MatchSquadPlan plan = MatchSquadRepository.getInstance().getPlan(selectedMatch.getId());
        if (plan != null) {
            addPlanPlayers(plan.getStartingPlayerIds(), startingPlayers);
            addPlanPlayers(plan.getSubstitutePlayerIds(), substitutePlayers);
        }
        rebuildAvailablePlayers();
        refreshLists();
    }

    private void addPlanPlayers(List<String> playerIds, List<Joueur> destination) {
        for (String playerId : playerIds) {
            for (Joueur player : eligiblePlayers) {
                if (playerId.equals(player.getId())) {
                    destination.add(player);
                    break;
                }
            }
        }
    }

    private void addSelectedPlayers(ListView sourceView, List<Joueur> destination,
                                   List<Joueur> otherSquad, int capacity) {
        if (selectedMatch == null) return;
        SparseBooleanArray checkedPositions = sourceView.getCheckedItemPositions();
        List<Joueur> additions = new ArrayList<>();

        boolean duplicateAcrossSquads = false;
        for (int i = 0; i < availablePlayers.size(); i++) {
            if (checkedPositions.get(i)) {
                Joueur player = availablePlayers.get(i);
                if (otherSquad.contains(player)) {
                    duplicateAcrossSquads = true;
                } else if (!destination.contains(player)) {
                    additions.add(player);
                }
            }
        }
        if (duplicateAcrossSquads) {
            Toast.makeText(this, R.string.error_squad_player_already_assigned, Toast.LENGTH_SHORT).show();
            clearChoices(sourceView);
            return;
        }
        if (destination.size() + additions.size() > capacity) {
            Toast.makeText(this, R.string.error_squad_capacity, Toast.LENGTH_SHORT).show();
            return;
        }
        destination.addAll(additions);
        clearChoices(sourceView);
        rebuildAvailablePlayers();
        refreshLists();
    }

    private void removeSelectedPlayers(ListView listView, List<Joueur> players) {
        SparseBooleanArray checkedPositions = listView.getCheckedItemPositions();
        boolean removedAny = false;
        for (int i = players.size() - 1; i >= 0; i--) {
            if (checkedPositions.get(i)) {
                players.remove(i);
                removedAny = true;
            }
        }
        clearChoices(listView);
        if (removedAny) {
            rebuildAvailablePlayers();
        }
        refreshLists();
    }

    private void rebuildAvailablePlayers() {
        availablePlayers.clear();
        for (Joueur player : eligiblePlayers) {
            if (!startingPlayers.contains(player) && !substitutePlayers.contains(player)) {
                availablePlayers.add(player);
            }
        }
    }

    private void clearChoices(ListView listView) {
        listView.clearChoices();
    }

    private void clearSquad() {
        startingPlayers.clear();
        substitutePlayers.clear();
    }

    private void refreshLists() {
        availableAdapter.clear();
        startingAdapter.clear();
        substituteAdapter.clear();
        for (Joueur player : availablePlayers) {
            availableAdapter.add(formatPlayer(player));
        }
        for (Joueur player : startingPlayers) {
            startingAdapter.add(formatPlayer(player));
        }
        for (Joueur player : substitutePlayers) {
            substituteAdapter.add(formatPlayer(player));
        }
        availableAdapter.notifyDataSetChanged();
        startingAdapter.notifyDataSetChanged();
        substituteAdapter.notifyDataSetChanged();
        clearChoices(listAvailable);
        clearChoices(listStarting);
        clearChoices(listSubstitutes);
        tvStartingCount.setText(getString(R.string.match_squad_starting_count,
                startingPlayers.size(), MatchSquadPlan.STARTING_PLAYER_COUNT));
        tvSubstituteCount.setText(getString(R.string.match_squad_substitute_count,
                substitutePlayers.size(), MatchSquadPlan.SUBSTITUTE_COUNT));
    }

    private String formatPlayer(Joueur player) {
        return getString(R.string.match_squad_player_label, player.getFullName(), player.getPoste());
    }

    private void savePlan() {
        if (selectedMatch == null) return;
        if (startingPlayers.size() != MatchSquadPlan.STARTING_PLAYER_COUNT
                || substitutePlayers.size() != MatchSquadPlan.SUBSTITUTE_COUNT) {
            Toast.makeText(this, getString(R.string.error_match_squad_counts,
                    MatchSquadPlan.STARTING_PLAYER_COUNT, MatchSquadPlan.SUBSTITUTE_COUNT),
                    Toast.LENGTH_LONG).show();
            return;
        }

        List<String> startingIds = new ArrayList<>();
        List<String> substituteIds = new ArrayList<>();
        for (Joueur player : startingPlayers) {
            startingIds.add(player.getId());
        }
        for (Joueur player : substitutePlayers) {
            substituteIds.add(player.getId());
        }
        MatchSquadPlan plan = new MatchSquadPlan(selectedMatch.getId(), startingIds, substituteIds);
        if (!SessionManager.getInstance().hasPermission(Permission.MANAGE_MATCH_SQUADS)
                || !SessionManager.getInstance().canAccessCategory(selectedMatch.getCategorie())
                || !MatchSquadRepository.getInstance().savePlan(plan)) {
            Toast.makeText(this, R.string.error_match_squad_save, Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, R.string.msg_match_squad_saved, Toast.LENGTH_SHORT).show();
    }
}

/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : PaiementsActivity.java
 * Description  : Activité interactive de suivi des cotisations et paiements (F9, Administrateur uniquement)
 * Responsable(s) :
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.kacm.academy.adapters.PaiementAdapter;
import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.data.PaiementRepository;
import com.kacm.academy.models.Joueur;
import com.kacm.academy.models.Paiement;
import com.kacm.academy.models.Permission;
import com.kacm.academy.utils.SessionManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class PaiementsActivity extends BaseActivity {

    private PaiementAdapter adapter;
    private final List<Paiement> paiementList = new ArrayList<>();
    private TextView tvSummary;
    private TextView tvEmpty;
    private String selectedFilter = "Tous";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paiements);

        if (!requirePermission(Permission.MANAGE_PAYMENTS)) {
            return;
        }

        applyEdgeToEdgePadding(R.id.mainPaiements);
        setupToolbar(getString(R.string.title_paiements), getString(R.string.subtitle_paiements), true);

        tvSummary = findViewById(R.id.tvPaiementsSummary);
        tvEmpty = findViewById(R.id.tvEmptyPaiements);
        Button btnAddPaiement = findViewById(R.id.btnAddPaiement);
        Spinner spinnerFilter = findViewById(R.id.spinnerFilterPaiement);
        ListView listViewPaiements = findViewById(R.id.listViewPaiements);

        List<String> filters = Arrays.asList("Tous", "Payées", "En attente");
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, filters);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);

        adapter = new PaiementAdapter(this, paiementList);
        listViewPaiements.setAdapter(adapter);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedFilter = filters.get(position);
                loadPaiements();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnAddPaiement.setOnClickListener(v -> showAddPaiementDialog());

        listViewPaiements.setOnItemClickListener((parent, view, position, id) -> {
            Paiement paiement = paiementList.get(position);
            PaiementRepository.getInstance().toggleStatut(paiement.getId());
            loadPaiements();
            String statusLabel = getString(!paiement.isPaye() ? R.string.paiement_status_paid : R.string.paiement_status_pending);
            Toast.makeText(this, getString(R.string.msg_paiement_toggled, paiement.getJoueurNom(), statusLabel), Toast.LENGTH_SHORT).show();
        });

        listViewPaiements.setOnItemLongClickListener((parent, view, position, id) -> {
            Paiement paiement = paiementList.get(position);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_title_confirm)
                    .setMessage(getString(R.string.dialog_msg_delete_paiement, paiement.getJoueurNom(), paiement.getPeriode()))
                    .setPositiveButton(R.string.btn_delete, (d, w) -> {
                        PaiementRepository.getInstance().removePaiement(paiement.getId());
                        loadPaiements();
                        Toast.makeText(this, R.string.msg_paiement_deleted, Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.btn_cancel, (d, w) -> d.dismiss())
                    .show();
            return true;
        });

        loadPaiements();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (SessionManager.getInstance().isAdmin()) {
            loadPaiements();
        }
    }

    private void loadPaiements() {
        List<Paiement> fetched = PaiementRepository.getInstance().getPaiementsFiltered(selectedFilter);
        paiementList.clear();
        paiementList.addAll(fetched);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        if (tvSummary != null) {
            int encaisse = PaiementRepository.getInstance().getTotalEncaisseMad();
            int attente = PaiementRepository.getInstance().getTotalEnAttenteMad();
            tvSummary.setText(getString(R.string.paiements_summary_format, encaisse, attente));
        }
        if (tvEmpty != null) {
            tvEmpty.setVisibility(paiementList.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    private void showAddPaiementDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_paiement, null);
        Spinner spinnerJoueur = dialogView.findViewById(R.id.spinnerPaiementJoueur);
        EditText etPeriode = dialogView.findViewById(R.id.etPaiementPeriode);
        EditText etMontant = dialogView.findViewById(R.id.etPaiementMontant);
        CheckBox cbPaye = dialogView.findViewById(R.id.cbPaiementPaye);

        List<Joueur> joueurs = JoueurRepository.getInstance().getJoueurs();
        if (joueurs.isEmpty()) {
            Toast.makeText(this, R.string.error_no_players_for_payment, Toast.LENGTH_SHORT).show();
            return;
        }
        List<String> playerLabels = new ArrayList<>();
        for (Joueur joueur : joueurs) {
            playerLabels.add(getString(R.string.payment_player_option, joueur.getFullName(), joueur.getCategorie()));
        }
        ArrayAdapter<String> playerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, playerLabels);
        playerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerJoueur.setAdapter(playerAdapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title_add_paiement)
                .setView(dialogView)
                .setPositiveButton(R.string.btn_add, null)
                .setNegativeButton(R.string.btn_cancel, (d, w) -> d.dismiss())
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String periode = etPeriode.getText().toString().trim();
            String montantStr = etMontant.getText().toString().trim();

            if (periode.isEmpty()) {
                Toast.makeText(this, R.string.error_paiement_fields, Toast.LENGTH_SHORT).show();
                return;
            }
            int montant;
            try {
                montant = Integer.parseInt(montantStr);
                if (montant <= 0) {
                    etMontant.setError(getString(R.string.error_paiement_montant));
                    return;
                }
            } catch (NumberFormatException e) {
                etMontant.setError(getString(R.string.error_paiement_montant));
                return;
            }

            Joueur joueur = joueurs.get(spinnerJoueur.getSelectedItemPosition());
            Paiement newPaiement = new Paiement(
                    UUID.randomUUID().toString(),
                    joueur.getId(),
                    joueur.getFullName(),
                    joueur.getCategorie(),
                    periode,
                    montant,
                    cbPaye.isChecked()
            );
            PaiementRepository.getInstance().addPaiement(newPaiement);
            loadPaiements();
            Toast.makeText(this, R.string.msg_paiement_added, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
    }
}

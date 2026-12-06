/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : PresencesActivity.java
 * Description  : Activité de suivi des présences et médical avec vérification de confidentialité Loi 09-08 et persistance
 * Responsable(s) :
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.data.PresenceRepository;
import com.kacm.academy.models.Joueur;
import com.kacm.academy.models.Permission;
import com.kacm.academy.models.Role;
import com.kacm.academy.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class PresencesActivity extends BaseActivity {

    private final List<Joueur> joueurs = new ArrayList<>();
    private final List<String> items = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private ListView listViewPresences;
    private TextView tvPresentCounter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_presences);

        if (!requireRole(Role.ADMINISTRATOR, Role.ENTRAINEUR, Role.STAFF_MEDICAL, Role.JOUEUR)) {
            return;
        }

        applyEdgeToEdgePadding(R.id.mainPresences);
        setupToolbar(getString(R.string.title_presences), getString(R.string.subtitle_presences), true);

        TextView tvPrivacyNotice = findViewById(R.id.tvPrivacyNotice);
        LinearLayout cardPresences = findViewById(R.id.cardPresences);
        tvPresentCounter = findViewById(R.id.tvPresentCounter);
        listViewPresences = findViewById(R.id.listViewPresences);
        Button btnValidate = findViewById(R.id.btnValidate);

        boolean isJoueurRole = SessionManager.getInstance().getCurrentRole() == Role.JOUEUR;
        boolean canTakeAttendance = SessionManager.getInstance().hasPermission(Permission.TAKE_ATTENDANCE);
        boolean canEditMedical = SessionManager.getInstance().hasPermission(Permission.EDIT_MEDICAL_STATUS);

        if (isJoueurRole) {
            tvPrivacyNotice.setVisibility(View.VISIBLE);
            cardPresences.setVisibility(View.GONE);
        } else {
            tvPrivacyNotice.setVisibility(View.GONE);
            cardPresences.setVisibility(View.VISIBLE);
            btnValidate.setVisibility(canTakeAttendance ? View.VISIBLE : View.GONE);

            adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, items);
            listViewPresences.setAdapter(adapter);
            listViewPresences.setChoiceMode(canTakeAttendance
                    ? ListView.CHOICE_MODE_MULTIPLE : ListView.CHOICE_MODE_NONE);

            loadPresences();

            if (canTakeAttendance) {
                listViewPresences.setOnItemClickListener((parent, view, position, id) -> updateCounter());
                btnValidate.setOnClickListener(v -> {
                    List<String> presentIds = new ArrayList<>();
                    for (int i = 0; i < joueurs.size(); i++) {
                        if (listViewPresences.isItemChecked(i)) {
                            presentIds.add(joueurs.get(i).getId());
                        }
                    }
                    PresenceRepository.getInstance().savePresences(presentIds);
                    Toast.makeText(this, getString(R.string.msg_presences_validated, presentIds.size()), Toast.LENGTH_LONG).show();
                });
            }

            if (canEditMedical) {
                listViewPresences.setOnItemLongClickListener((parent, view, position, id) -> {
                    showMedicalStatusDialog(joueurs.get(position), position);
                    return true;
                });
            }
        }
    }

    private void loadPresences() {
        joueurs.clear();
        for (Joueur joueur : JoueurRepository.getInstance().getJoueurs()) {
            if (SessionManager.getInstance().canAccessCategory(joueur.getCategorie())) {
                joueurs.add(joueur);
            }
        }
        items.clear();
        for (Joueur j : joueurs) {
            items.add(getString(R.string.presence_item_format, j.getFullName(), j.getCategorie(), j.getStatusMedical()));
        }
        adapter.notifyDataSetChanged();

        for (int i = 0; i < joueurs.size(); i++) {
            listViewPresences.setItemChecked(i, PresenceRepository.getInstance().isPresent(joueurs.get(i)));
        }
        updateCounter();
    }

    private void showMedicalStatusDialog(Joueur joueur, int position) {
        if (!SessionManager.getInstance().hasPermission(Permission.EDIT_MEDICAL_STATUS)) {
            Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
            return;
        }
        String[] statuts = {"Apte", "En rééducation", "Inapte"};
        int currentIdx = 0;
        for (int i = 0; i < statuts.length; i++) {
            if (statuts[i].equalsIgnoreCase(joueur.getStatusMedical())) {
                currentIdx = i;
                break;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_title_medical_status, joueur.getFullName()))
                .setSingleChoiceItems(statuts, currentIdx, (dialog, which) -> {
                    String newStatus = statuts[which];
                    joueur.setStatusMedical(newStatus);
                    JoueurRepository.getInstance().updateJoueur(joueur);
                    items.set(position, getString(R.string.presence_item_format, joueur.getFullName(), joueur.getCategorie(), newStatus));
                    adapter.notifyDataSetChanged();
                    if (!"Apte".equalsIgnoreCase(newStatus)) {
                        listViewPresences.setItemChecked(position, false);
                    }
                    updateCounter();
                    Toast.makeText(this, getString(R.string.msg_medical_updated, newStatus), Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.btn_cancel, (d, w) -> d.dismiss())
                .show();
    }

    private void updateCounter() {
        int checked = listViewPresences.getCheckedItemCount();
        tvPresentCounter.setText(getString(R.string.presences_counter_format, checked, joueurs.size()));
    }
}

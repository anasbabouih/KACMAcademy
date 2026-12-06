/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : EntrainementsActivity.java
 * Description  : Activité gérant le planning des entraînements avec ajout, modification, suppression et mode lecture pour les joueurs
 * Responsable(s) :
 *   - ZAINEB NEFZAOUI
 */
package com.kacm.academy;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.kacm.academy.adapters.EntrainementAdapter;
import com.kacm.academy.data.EntrainementRepository;
import com.kacm.academy.models.Entrainement;
import com.kacm.academy.models.Permission;
import com.kacm.academy.utils.SessionManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class EntrainementsActivity extends BaseActivity {

    private EntrainementAdapter adapter;
    private final List<Entrainement> entrainementList = new ArrayList<>();
    private TextView tvEmptyEntrainements;
    private boolean canManage = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entrainements);

        if (!requirePermission(Permission.VIEW_TRAININGS)) {
            return;
        }

        canManage = SessionManager.getInstance().hasPermission(Permission.MANAGE_TRAININGS);

        applyEdgeToEdgePadding(R.id.mainEntrainements);
        setupToolbar(getString(R.string.title_entrainements), getString(R.string.subtitle_entrainements), true);

        Button btnAddEntrainement = findViewById(R.id.btnAddEntrainement);
        Button btnMatchSquad = findViewById(R.id.btnMatchSquad);
        ListView listViewEntrainements = findViewById(R.id.listViewEntrainements);
        tvEmptyEntrainements = findViewById(R.id.tvEmptyEntrainements);

        adapter = new EntrainementAdapter(this, entrainementList);
        listViewEntrainements.setAdapter(adapter);
        loadEntrainements();

        if (canManage) {
            btnAddEntrainement.setVisibility(View.VISIBLE);
            btnAddEntrainement.setOnClickListener(v -> showEntrainementDialog(null));

            listViewEntrainements.setOnItemClickListener((parent, view, position, id) -> {
                Entrainement ent = entrainementList.get(position);
                if (SessionManager.getInstance().canAccessCategory(ent.getCategorie())) {
                    showEntrainementDialog(ent);
                }
            });

            listViewEntrainements.setOnItemLongClickListener((parent, view, position, id) -> {
                Entrainement ent = entrainementList.get(position);
                if (!SessionManager.getInstance().canAccessCategory(ent.getCategorie())) {
                    return true;
                }
                new AlertDialog.Builder(this)
                        .setTitle(R.string.dialog_title_delete_entrainement)
                        .setMessage(getString(R.string.dialog_msg_delete_entrainement, ent.getTitre()))
                        .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                            EntrainementRepository.getInstance().removeEntrainement(ent.getId());
                            loadEntrainements();
                            Toast.makeText(this, R.string.msg_entrainement_deleted, Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(R.string.btn_cancel, (dialog, which) -> dialog.dismiss())
                        .show();
                return true;
            });
        } else {
            btnAddEntrainement.setVisibility(View.GONE);
        }
        btnMatchSquad.setVisibility(SessionManager.getInstance()
                .hasPermission(Permission.MANAGE_MATCH_SQUADS) ? View.VISIBLE : View.GONE);
        btnMatchSquad.setOnClickListener(v ->
                startActivity(new android.content.Intent(this, MatchSquadActivity.class)));
    }

    private void loadEntrainements() {
        List<Entrainement> fetched = EntrainementRepository.getInstance().getEntrainements();
        entrainementList.clear();
        for (Entrainement entrainement : fetched) {
            boolean allCategories = "Toutes catégories".equalsIgnoreCase(entrainement.getCategorie());
            if (allCategories || SessionManager.getInstance().canAccessCategory(entrainement.getCategorie())) {
                entrainementList.add(entrainement);
            }
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        if (tvEmptyEntrainements != null) {
            tvEmptyEntrainements.setVisibility(entrainementList.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    private void showEntrainementDialog(Entrainement existing) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_entrainement, null);
        EditText etTitre = dialogView.findViewById(R.id.etDialogTitre);
        Spinner spinnerCategorie = dialogView.findViewById(R.id.spinnerDialogCategorie);
        Button btnPickDate = dialogView.findViewById(R.id.btnDialogDate);
        Button btnPickTime = dialogView.findViewById(R.id.btnDialogTime);
        CheckBox cbUrgent = dialogView.findViewById(R.id.cbDialogUrgent);

        String[] allCategories = {"Équipe A", "Juniors", "Cadets", "Toutes catégories"};
        List<String> allowedCategories = new ArrayList<>();
        for (String category : allCategories) {
            if (SessionManager.getInstance().canAccessCategory(category)) {
                allowedCategories.add(category);
            }
        }
        String[] categories = allowedCategories.toArray(new String[0]);
        if (categories.length == 0) {
            Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
            return;
        }
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(catAdapter);

        Calendar now = Calendar.getInstance();
        final String[] pickedDate = {
                existing != null ? existing.getDate() : String.format(
                        Locale.getDefault(), "%02d/%02d/%d",
                        now.get(Calendar.DAY_OF_MONTH), now.get(Calendar.MONTH) + 1, now.get(Calendar.YEAR))
        };
        final String[] pickedTime = {
                existing != null ? existing.getHeure() : String.format(
                        Locale.getDefault(), "%02d:%02d",
                        now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE))
        };

        if (existing != null) {
            etTitre.setText(existing.getTitre());
            cbUrgent.setChecked(existing.isUrgent());
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equalsIgnoreCase(existing.getCategorie())) {
                    spinnerCategorie.setSelection(i);
                    break;
                }
            }
        }

        btnPickDate.setText(getString(R.string.label_date_selected, pickedDate[0]));
        btnPickTime.setText(getString(R.string.label_time_selected, pickedTime[0]));

        btnPickDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                pickedDate[0] = String.format(Locale.getDefault(), "%02d/%02d/%d", day, (month + 1), year);
                btnPickDate.setText(getString(R.string.label_date_selected, pickedDate[0]));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnPickTime.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                pickedTime[0] = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                btnPickTime.setText(getString(R.string.label_time_selected, pickedTime[0]));
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        });

        int titleRes = existing != null ? R.string.dialog_title_edit_entrainement : R.string.dialog_title_add_entrainement;
        int positiveRes = existing != null ? R.string.btn_save : R.string.btn_add;

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(titleRes)
                .setView(dialogView)
                .setPositiveButton(positiveRes, null)
                .setNegativeButton(R.string.btn_cancel, (d, which) -> d.dismiss())
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String titre = etTitre.getText().toString().trim();
            String categorie = spinnerCategorie.getSelectedItem().toString();
            boolean urgent = cbUrgent.isChecked();

            if (!SessionManager.getInstance().hasPermission(Permission.MANAGE_TRAININGS)
                    || !SessionManager.getInstance().canAccessCategory(categorie)
                    || (existing != null && !SessionManager.getInstance().canAccessCategory(existing.getCategorie()))) {
                Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
                return;
            }
            if (titre.isEmpty()) {
                etTitre.setError(getString(R.string.error_titre_required));
                return;
            }

            if (existing != null) {
                existing.setTitre(titre);
                existing.setDate(pickedDate[0]);
                existing.setHeure(pickedTime[0]);
                existing.setCategorie(categorie);
                existing.setUrgent(urgent);
                EntrainementRepository.getInstance().updateEntrainement(existing);
                Toast.makeText(this, R.string.msg_entrainement_updated, Toast.LENGTH_SHORT).show();
            } else {
                String id = UUID.randomUUID().toString();
                Entrainement newEnt = new Entrainement(id, titre, pickedDate[0], pickedTime[0], categorie, urgent);
                EntrainementRepository.getInstance().addEntrainement(newEnt);
                Toast.makeText(this, R.string.msg_entrainement_added, Toast.LENGTH_SHORT).show();
            }
            loadEntrainements();
            dialog.dismiss();
        });
    }
}

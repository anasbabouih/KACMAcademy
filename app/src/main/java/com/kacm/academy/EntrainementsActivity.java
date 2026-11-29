/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : EntrainementsActivity.java
 * Description  : Activité gérant le planning des entraînements avec validation anti-fermeture de dialogue
 * Responsable(s) :

 *   - ZAINEB NEFZAOUI

 */
package com.kacm.academy;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.kacm.academy.adapters.EntrainementAdapter;
import com.kacm.academy.data.EntrainementRepository;
import com.kacm.academy.models.Entrainement;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class EntrainementsActivity extends BaseActivity {

    private EntrainementAdapter adapter;
    private List<Entrainement> entrainementList;
    private String selectedDate = "15/06/2026";
    private String selectedTime = "16:00";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entrainements);

        applyEdgeToEdgePadding(R.id.mainEntrainements);
        setupToolbar("KACM Academy - Planning", "Entraînements & Matchs", true);

        Button btnAddEntrainement = findViewById(R.id.btnAddEntrainement);
        ListView listViewEntrainements = findViewById(R.id.listViewEntrainements);

        loadEntrainements();

        adapter = new EntrainementAdapter(this, entrainementList);
        listViewEntrainements.setAdapter(adapter);

        btnAddEntrainement.setOnClickListener(v -> showAddEntrainementDialog());

        listViewEntrainements.setOnItemLongClickListener((parent, view, position, id) -> {
            Entrainement ent = entrainementList.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Supprimer l'événement")
                    .setMessage("Voulez-vous vraiment supprimer \"" + ent.getTitre() + "\" ?")
                    .setPositiveButton("Supprimer", (dialog, which) -> {
                        EntrainementRepository.getInstance().removeEntrainement(ent.getId());
                        loadEntrainements();
                        adapter.notifyDataSetChanged();
                        Toast.makeText(this, "Événement supprimé avec succès", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss())
                    .show();
            return true;
        });
    }

    private void loadEntrainements() {
        entrainementList = EntrainementRepository.getInstance().getEntrainements();
        if (adapter != null) {
            adapter.clear();
            adapter.addAll(entrainementList);
        }
    }

    private void showAddEntrainementDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_entrainement, null);
        EditText etTitre = dialogView.findViewById(R.id.etDialogTitre);
        EditText etCategorie = dialogView.findViewById(R.id.etDialogCategorie);
        Button btnPickDate = dialogView.findViewById(R.id.btnDialogDate);
        Button btnPickTime = dialogView.findViewById(R.id.btnDialogTime);
        CheckBox cbUrgent = dialogView.findViewById(R.id.cbDialogUrgent);

        btnPickDate.setText("Date : " + selectedDate);
        btnPickTime.setText("Heure : " + selectedTime);

        btnPickDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", day, (month + 1), year);
                btnPickDate.setText("Date : " + selectedDate);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnPickTime.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                btnPickTime.setText("Heure : " + selectedTime);
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Planifier un événement")
                .setView(dialogView)
                .setPositiveButton("Ajouter", null)
                .setNegativeButton("Annuler", (d, which) -> d.dismiss())
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String titre = etTitre.getText().toString().trim();
            String categorie = etCategorie.getText().toString().trim();
            boolean urgent = cbUrgent.isChecked();

            if (titre.isEmpty()) {
                etTitre.setError("Veuillez saisir un titre");
                return;
            }
            if (categorie.isEmpty()) {
                etCategorie.setError("Veuillez saisir une catégorie");
                return;
            }

            String id = UUID.randomUUID().toString();
            Entrainement newEnt = new Entrainement(id, titre, selectedDate, selectedTime, categorie, urgent);
            EntrainementRepository.getInstance().addEntrainement(newEnt);
            loadEntrainements();
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Événement planifié avec succès !", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
    }
}

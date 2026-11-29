/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : AjoutJoueurActivity.java
 * Description  : Activité formulaire d'ajout et modification de joueur avec Spinners et validation
 * Responsable(s) :

 *   - ISMAIL LAMRANI
 */
package com.kacm.academy;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;

import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.models.Constants;
import com.kacm.academy.models.Joueur;

import java.util.UUID;

public class AjoutJoueurActivity extends BaseActivity {

    private EditText etNom, etPrenom, etAge;
    private Spinner spinnerPoste, spinnerCategorie;
    private RadioButton rbDroit;
    private CheckBox cbCertificat;

    private String joueurIdToEdit = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_joueur);

        applyEdgeToEdgePadding(R.id.mainAjoutJoueur);
        setupToolbar(getString(R.string.title_ajout_joueur), getString(R.string.subtitle_ajout_joueur), true);

        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etAge = findViewById(R.id.etAge);
        spinnerPoste = findViewById(R.id.spinnerPoste);
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        rbDroit = findViewById(R.id.rbDroit);
        cbCertificat = findViewById(R.id.cbCertificat);
        Button btnSaveJoueur = findViewById(R.id.btnSaveJoueur);

        // Spinners setup
        String[] postes = {"Attaquant", "Milieu", "Défenseur", "Gardien"};
        ArrayAdapter<String> posteAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, postes);
        posteAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPoste.setAdapter(posteAdapter);

        String[] categories = {"Équipe A", "Juniors", "Cadets"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(catAdapter);

        // Check if editing existing player
        if (getIntent().hasExtra(Constants.EXTRA_JOUEUR_ID)) {
            joueurIdToEdit = getIntent().getStringExtra(Constants.EXTRA_JOUEUR_ID);
            Joueur j = JoueurRepository.getInstance().getJoueurById(joueurIdToEdit);
            if (j != null) {
                etNom.setText(j.getNom());
                etPrenom.setText(j.getPrenom());
                etAge.setText(String.valueOf(j.getAge()));
                // Select spinner values
                setSpinnerSelection(spinnerPoste, postes, j.getPoste());
                setSpinnerSelection(spinnerCategorie, categories, j.getCategorie());
                btnSaveJoueur.setText("Modifier le Joueur");
            }
        }

        btnSaveJoueur.setOnClickListener(v -> saveJoueur());
    }

    private void setSpinnerSelection(Spinner spinner, String[] items, String value) {
        for (int i = 0; i < items.length; i++) {
            if (items[i].equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void saveJoueur() {
        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String poste = spinnerPoste.getSelectedItem().toString();
        String categorie = spinnerCategorie.getSelectedItem().toString();

        if (nom.isEmpty()) {
            etNom.setError("Veuillez saisir le nom");
            return;
        }
        if (prenom.isEmpty()) {
            etPrenom.setError("Veuillez saisir le prénom");
            return;
        }
        if (ageStr.isEmpty()) {
            etAge.setError("Veuillez saisir l'âge");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            etAge.setError("Âge invalide");
            return;
        }

        // Validation âge entre 10 et 45 ans
        if (age < 10 || age > 45) {
            etAge.setError("L'âge doit être compris entre 10 et 45 ans");
            return;
        }

        if (!cbCertificat.isChecked()) {
            Toast.makeText(this, "Le certificat médical valide est obligatoire", Toast.LENGTH_SHORT).show();
            return;
        }

        String statusMedical = cbCertificat.isChecked() ? "Apte" : "Inapte";

        if (joueurIdToEdit != null) {
            Joueur existing = JoueurRepository.getInstance().getJoueurById(joueurIdToEdit);
            if (existing != null) {
                existing.setNom(nom);
                existing.setPrenom(prenom);
                existing.setAge(age);
                existing.setPoste(poste);
                existing.setCategorie(categorie);
                existing.setStatusMedical(statusMedical);
                JoueurRepository.getInstance().updateJoueur(existing);
                Toast.makeText(this, R.string.msg_item_updated, Toast.LENGTH_SHORT).show();
            }
        } else {
            String id = UUID.randomUUID().toString();
            Joueur newJoueur = new Joueur(id, nom, prenom, poste, age, categorie, 0, 0, statusMedical);
            JoueurRepository.getInstance().addJoueur(newJoueur);
            Toast.makeText(this, R.string.msg_item_added, Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}

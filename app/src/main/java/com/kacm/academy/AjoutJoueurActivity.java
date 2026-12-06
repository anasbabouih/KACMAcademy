/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : AjoutJoueurActivity.java
 * Description  : Activité formulaire d'ajout et modification de joueur avec Spinners, RadioButtons et validation
 * Responsable(s) :
 *   - WIAME AKOUBRI
 */
package com.kacm.academy;

import android.os.Bundle;
import android.util.Patterns;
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
import com.kacm.academy.models.Permission;
import com.kacm.academy.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AjoutJoueurActivity extends BaseActivity {

    private EditText etNom, etPrenom, etAge, etEmail, etMatchsJoues, etButsMarques;
    private Spinner spinnerPoste, spinnerCategorie, spinnerStatutMedical;
    private RadioButton rbDroit, rbGauche;
    private CheckBox cbCertificat;
    private boolean canEditMedical;

    private String joueurIdToEdit = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_joueur);

        if (!requirePermission(Permission.EDIT_PLAYERS)) {
            return;
        }

        applyEdgeToEdgePadding(R.id.mainAjoutJoueur);
        setupToolbar(getString(R.string.title_ajout_joueur), getString(R.string.subtitle_ajout_joueur), true);

        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etAge = findViewById(R.id.etAge);
        etEmail = findViewById(R.id.etEmailJoueur);
        etMatchsJoues = findViewById(R.id.etMatchsJoues);
        etButsMarques = findViewById(R.id.etButsMarques);
        spinnerPoste = findViewById(R.id.spinnerPoste);
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        spinnerStatutMedical = findViewById(R.id.spinnerStatutMedical);
        rbDroit = findViewById(R.id.rbDroit);
        rbGauche = findViewById(R.id.rbGauche);
        cbCertificat = findViewById(R.id.cbCertificat);
        Button btnSaveJoueur = findViewById(R.id.btnSaveJoueur);

        String[] postes = {"Attaquant", "Milieu", "Défenseur", "Gardien"};
        ArrayAdapter<String> posteAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, postes);
        posteAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPoste.setAdapter(posteAdapter);

        canEditMedical = SessionManager.getInstance().hasPermission(Permission.EDIT_MEDICAL_STATUS);
        String[] allCategories = {"Équipe A", "Juniors", "Cadets"};
        List<String> categoriesList = new ArrayList<>();
        for (String category : allCategories) {
            if (SessionManager.getInstance().canAccessCategory(category)) {
                categoriesList.add(category);
            }
        }
        if (categoriesList.isEmpty()) {
            Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        String[] categories = categoriesList.toArray(new String[0]);
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(catAdapter);

        String[] statutsMedicaux = {"Apte", "En rééducation", "Inapte"};
        ArrayAdapter<String> medicalAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statutsMedicaux);
        medicalAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatutMedical.setAdapter(medicalAdapter);

        cbCertificat.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isChecked) {
                spinnerStatutMedical.setSelection(2); // Inapte
            } else if (spinnerStatutMedical.getSelectedItemPosition() == 2) {
                spinnerStatutMedical.setSelection(0); // Apte
            }
        });
        spinnerStatutMedical.setEnabled(canEditMedical);
        cbCertificat.setEnabled(canEditMedical);

        if (getIntent().hasExtra(Constants.EXTRA_JOUEUR_ID)) {
            joueurIdToEdit = getIntent().getStringExtra(Constants.EXTRA_JOUEUR_ID);
            Joueur j = JoueurRepository.getInstance().getJoueurById(joueurIdToEdit);
            if (j != null && SessionManager.getInstance().canAccessCategory(j.getCategorie())) {
                etNom.setText(j.getNom());
                etPrenom.setText(j.getPrenom());
                etAge.setText(String.valueOf(j.getAge()));
                etEmail.setText(j.getEmail());
                etMatchsJoues.setText(String.valueOf(j.getMatchJoues()));
                etButsMarques.setText(String.valueOf(j.getButsMarques()));
                setSpinnerSelection(spinnerPoste, postes, j.getPoste());
                setSpinnerSelection(spinnerCategorie, categories, j.getCategorie());
                setSpinnerSelection(spinnerStatutMedical, statutsMedicaux, j.getStatusMedical());

                if ("Gaucher".equalsIgnoreCase(j.getPiedFort())) {
                    rbGauche.setChecked(true);
                } else {
                    rbDroit.setChecked(true);
                }
                cbCertificat.setChecked(!"Inapte".equalsIgnoreCase(j.getStatusMedical()));
                btnSaveJoueur.setText(R.string.btn_update_joueur);
            } else {
                Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        }

        btnSaveJoueur.setOnClickListener(v -> saveJoueur());
    }

    private void setSpinnerSelection(Spinner spinner, String[] items, String value) {
        if (value == null) return;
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
        String email = etEmail.getText().toString().trim();
        String matchsStr = etMatchsJoues.getText().toString().trim();
        String butsStr = etButsMarques.getText().toString().trim();
        String poste = spinnerPoste.getSelectedItem().toString();
        String categorie = spinnerCategorie.getSelectedItem().toString();

        if (nom.isEmpty()) {
            etNom.setError(getString(R.string.error_nom_required));
            return;
        }
        if (prenom.isEmpty()) {
            etPrenom.setError(getString(R.string.error_prenom_required));
            return;
        }
        if (ageStr.isEmpty()) {
            etAge.setError(getString(R.string.error_age_required));
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            etAge.setError(getString(R.string.error_age_invalid));
            return;
        }

        if (age < 10 || age > 45) {
            etAge.setError(getString(R.string.error_age_range));
            return;
        }
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_player_email_invalid));
            return;
        }
        if (JoueurRepository.getInstance().emailInUse(email, joueurIdToEdit)) {
            etEmail.setError(getString(R.string.error_player_email_exists));
            return;
        }

        int matchsJoues = 0;
        if (!matchsStr.isEmpty()) {
            try {
                matchsJoues = Integer.parseInt(matchsStr);
                if (matchsJoues < 0) {
                    etMatchsJoues.setError(getString(R.string.error_stats_invalid));
                    return;
                }
            } catch (NumberFormatException e) {
                etMatchsJoues.setError(getString(R.string.error_stats_invalid));
                return;
            }
        }

        int butsMarques = 0;
        if (!butsStr.isEmpty()) {
            try {
                butsMarques = Integer.parseInt(butsStr);
                if (butsMarques < 0) {
                    etButsMarques.setError(getString(R.string.error_stats_invalid));
                    return;
                }
            } catch (NumberFormatException e) {
                etButsMarques.setError(getString(R.string.error_stats_invalid));
                return;
            }
        }

        String piedFort = rbGauche.isChecked() ? getString(R.string.rb_gauche) : getString(R.string.rb_droit);
        String statusMedical = canEditMedical
                ? (cbCertificat.isChecked() ? spinnerStatutMedical.getSelectedItem().toString() : "Inapte")
                : "Inapte";

        if (joueurIdToEdit != null) {
            Joueur existing = JoueurRepository.getInstance().getJoueurById(joueurIdToEdit);
            if (existing != null) {
                existing.setNom(nom);
                existing.setPrenom(prenom);
                existing.setAge(age);
                existing.setPoste(poste);
                existing.setCategorie(categorie);
                existing.setEmail(email.isEmpty() ? null : email);
                existing.setMatchJoues(matchsJoues);
                existing.setButsMarques(butsMarques);
                if (canEditMedical) {
                    existing.setStatusMedical(statusMedical);
                }
                existing.setPiedFort(piedFort);
                JoueurRepository.getInstance().updateJoueur(existing);
                com.kacm.academy.data.UserRepository.getInstance()
                        .updateCategoryForJoueur(existing.getId(), categorie);
                Toast.makeText(this, R.string.msg_item_updated, Toast.LENGTH_SHORT).show();
            }
        } else {
            String id = UUID.randomUUID().toString();
            if (!SessionManager.getInstance().canAccessCategory(categorie)) {
                Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_SHORT).show();
                return;
            }
            Joueur newJoueur = new Joueur(id, nom, prenom, poste, age, categorie, matchsJoues, butsMarques,
                    statusMedical, piedFort, email.isEmpty() ? null : email);
            if (!JoueurRepository.getInstance().addJoueur(newJoueur)) {
                etEmail.setError(getString(R.string.error_player_email_exists));
                return;
            }
            Toast.makeText(this, R.string.msg_item_added, Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}

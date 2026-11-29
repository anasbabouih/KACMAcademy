/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : AjoutCompteActivity.java
 * Description  : Activité formulaire pour la création d'un compte utilisateur avec validation rigoureuse (Admin uniquement)
 * Responsable(s) :
 *   - ANAS BABOUIH

 */
package com.kacm.academy;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.kacm.academy.data.UserRepository;
import com.kacm.academy.models.Role;
import com.kacm.academy.models.User;
import com.kacm.academy.utils.PasswordUtils;
import com.kacm.academy.utils.SessionManager;

public class AjoutCompteActivity extends BaseActivity {

    private EditText etUsername, etPassword, etConfirmPassword;
    private Spinner spinnerRole, spinnerCategorie;

    private final Role[] allowedRoles = {
            Role.JOUEUR,
            Role.STAFF_MEDICAL,
            Role.ENTRAINEUR,
            Role.PROSPECTEUR
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_compte);

        // Access Control (Admin only)
        if (!SessionManager.getInstance().isAdmin()) {
            Toast.makeText(this, R.string.error_admin_only, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        applyEdgeToEdgePadding(R.id.mainAjoutCompte);
        setupToolbar(getString(R.string.title_ajout_compte), getString(R.string.subtitle_ajout_compte), true);

        etUsername = findViewById(R.id.etUsernameCompte);
        etPassword = findViewById(R.id.etPasswordCompte);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        spinnerCategorie = findViewById(R.id.spinnerCategorieCompte);
        Button btnSaveCompte = findViewById(R.id.btnSaveCompte);

        // Populate Role Spinner (Excluding ADMINISTRATOR)
        String[] roleNames = new String[allowedRoles.length];
        for (int i = 0; i < allowedRoles.length; i++) {
            roleNames[i] = allowedRoles[i].getDisplayName();
        }
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roleNames);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(roleAdapter);

        // Populate Category Spinner
        String[] categories = {"Cadets", "Juniors", "Équipe A", "Toutes catégories"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(catAdapter);

        btnSaveCompte.setOnClickListener(v -> saveCompte());
    }

    private void saveCompte() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        // Validation username
        if (username.isEmpty()) {
            etUsername.setError("Veuillez saisir un nom d'utilisateur");
            return;
        }
        if (username.length() < 4) {
            etUsername.setError(getString(R.string.error_username_length));
            return;
        }
        if (username.contains(" ")) {
            etUsername.setError(getString(R.string.error_username_spaces));
            return;
        }
        if (UserRepository.getInstance().usernameExists(username)) {
            etUsername.setError(getString(R.string.error_username_exists));
            return;
        }

        // Validation password
        if (password.isEmpty()) {
            etPassword.setError("Veuillez saisir un mot de passe");
            return;
        }
        if (password.length() < 6) {
            etPassword.setError(getString(R.string.error_password_length));
            return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError(getString(R.string.error_password_match));
            return;
        }

        Role selectedRole = allowedRoles[spinnerRole.getSelectedItemPosition()];
        String category = spinnerCategorie.getSelectedItem().toString();

        String hashedPassword = PasswordUtils.hashPassword(password);
        User newUser = new User(username, hashedPassword, selectedRole, category);

        boolean added = UserRepository.getInstance().addUser(newUser);
        if (added) {
            Toast.makeText(this, R.string.msg_compte_added, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            etUsername.setError(getString(R.string.error_username_exists));
        }
    }
}

/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : AjoutCompteActivity.java
 * Description  : Activité formulaire pour la création d'un compte utilisateur avec validation rigoureuse (Admin uniquement)
 * Responsable(s) :
 *   - ANAS BABOUIH
 */
package com.kacm.academy;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.data.UserRepository;
import com.kacm.academy.models.Constants;
import com.kacm.academy.models.Joueur;
import com.kacm.academy.models.Permission;
import com.kacm.academy.models.Role;
import com.kacm.academy.models.User;
import com.kacm.academy.utils.PasswordUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AjoutCompteActivity extends BaseActivity {

    private EditText etUsername, etPassword, etConfirmPassword;
    private EditText etPlayerEmail, etPlayerFirstName, etPlayerLastName, etPlayerAge;
    private Spinner spinnerRole, spinnerCategorie;
    private Spinner spinnerPlayerPosition;
    private LinearLayout playerAccountFields;
    private TextView tvPlayerLinkStatus;
    private Role[] formRoles;
    private String[] accountCategories;
    private String editingUsername;
    private Joueur matchedPlayer;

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

        if (!requirePermission(Permission.MANAGE_ACCOUNTS)) {
            return;
        }

        applyEdgeToEdgePadding(R.id.mainAjoutCompte);

        etUsername = findViewById(R.id.etUsernameCompte);
        etPassword = findViewById(R.id.etPasswordCompte);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        spinnerCategorie = findViewById(R.id.spinnerCategorieCompte);
        etPlayerEmail = findViewById(R.id.etPlayerEmail);
        etPlayerFirstName = findViewById(R.id.etPlayerFirstName);
        etPlayerLastName = findViewById(R.id.etPlayerLastName);
        etPlayerAge = findViewById(R.id.etPlayerAge);
        spinnerPlayerPosition = findViewById(R.id.spinnerPlayerPosition);
        playerAccountFields = findViewById(R.id.playerAccountFields);
        tvPlayerLinkStatus = findViewById(R.id.tvPlayerLinkStatus);
        Button btnSaveCompte = findViewById(R.id.btnSaveCompte);

        editingUsername = getIntent().getStringExtra(Constants.EXTRA_EDIT_USERNAME);
        User editingUser = editingUsername != null
                ? UserRepository.getInstance().getUserByUsername(editingUsername) : null;
        if (editingUsername != null && editingUser == null) {
            Toast.makeText(this, R.string.error_account_update, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        setupToolbar(
                getString(editingUser != null ? R.string.title_edit_compte : R.string.title_ajout_compte),
                getString(editingUser != null ? R.string.subtitle_edit_compte : R.string.subtitle_ajout_compte),
                true
        );
        formRoles = editingUser != null && editingUser.getRole() == Role.ADMINISTRATOR
                ? new Role[]{Role.ADMINISTRATOR, Role.JOUEUR, Role.STAFF_MEDICAL, Role.ENTRAINEUR, Role.PROSPECTEUR}
                : allowedRoles;
        String[] roleNames = new String[formRoles.length];
        for (int i = 0; i < formRoles.length; i++) {
            roleNames[i] = formRoles[i].getDisplayName();
        }
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roleNames);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(roleAdapter);

        List<String> categoriesList = new ArrayList<>();
        categoriesList.add(getString(R.string.select_account_category));
        categoriesList.add("Cadets");
        categoriesList.add("Juniors");
        categoriesList.add("Équipe A");
        categoriesList.add("Toutes catégories");
        categoriesList.add("Détection & Scouting");
        if (editingUser != null && !categoriesList.contains(editingUser.getCategory())) {
            categoriesList.add(editingUser.getCategory());
        }
        accountCategories = categoriesList.toArray(new String[0]);
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, accountCategories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(catAdapter);

        String[] positions = {
                getString(R.string.select_player_position), "Attaquant", "Milieu", "Défenseur", "Gardien"
        };
        ArrayAdapter<String> positionAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, positions);
        positionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPlayerPosition.setAdapter(positionAdapter);

        spinnerRole.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                boolean playerRole = formRoles[position] == Role.JOUEUR;
                playerAccountFields.setVisibility(playerRole ? View.VISIBLE : View.GONE);
                if (playerRole) {
                    updatePlayerMatch();
                } else {
                    matchedPlayer = null;
                    spinnerCategorie.setEnabled(true);
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        etPlayerEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (spinnerRole.getSelectedItemPosition() >= 0
                        && formRoles[spinnerRole.getSelectedItemPosition()] == Role.JOUEUR) {
                    updatePlayerMatch();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        if (editingUser != null) {
            etUsername.setText(editingUser.getUsername());
            etUsername.setEnabled(false);
            ((com.google.android.material.textfield.TextInputLayout) findViewById(R.id.passwordCompteLayout))
                    .setHint(getString(R.string.hint_password_optional));
            ((com.google.android.material.textfield.TextInputLayout) findViewById(R.id.confirmPasswordCompteLayout))
                    .setHint(getString(R.string.hint_confirm_password_optional));
            for (int i = 0; i < formRoles.length; i++) {
                if (formRoles[i] == editingUser.getRole()) {
                    spinnerRole.setSelection(i);
                    break;
                }
            }
            setCategorySelection(editingUser.getCategory(), accountCategories);
            if (editingUser.getJoueurId() != null) {
                Joueur linkedPlayer = JoueurRepository.getInstance().getJoueurById(editingUser.getJoueurId());
                if (linkedPlayer != null && linkedPlayer.getEmail() != null) {
                    etPlayerEmail.setText(linkedPlayer.getEmail());
                }
            }
            btnSaveCompte.setText(R.string.btn_update_compte);
        }

        btnSaveCompte.setOnClickListener(v -> saveCompte());
    }

    private void saveCompte() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        if (username.isEmpty()) {
            etUsername.setError(getString(R.string.error_username_required));
            return;
        }
        if (username.length() < 4) {
            etUsername.setError(getString(R.string.error_username_length));
            return;
        }
        if (username.contains(" ") || username.contains("\t") || username.contains("\n")) {
            etUsername.setError(getString(R.string.error_username_spaces));
            return;
        }
        if (editingUsername == null && UserRepository.getInstance().usernameExists(username)) {
            etUsername.setError(getString(R.string.error_username_exists));
            return;
        }

        if (editingUsername == null || !password.isEmpty()) {
            if (password.isEmpty()) {
                etPassword.setError(getString(R.string.error_password_required));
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
        }

        Role selectedRole = formRoles[spinnerRole.getSelectedItemPosition()];
        String category = spinnerCategorie.getSelectedItem().toString();
        if (spinnerCategorie.getSelectedItemPosition() == 0) {
            Toast.makeText(this, R.string.error_player_category_required, Toast.LENGTH_SHORT).show();
            return;
        }
        String joueurId = null;
        Joueur joueurToCreate = null;

        if (selectedRole == Role.JOUEUR) {
            String email = etPlayerEmail.getText().toString().trim();
            if (email.isEmpty()) {
                etPlayerEmail.setError(getString(R.string.error_player_email_required));
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etPlayerEmail.setError(getString(R.string.error_player_email_invalid));
                return;
            }

            matchedPlayer = JoueurRepository.getInstance().getJoueurByEmail(email);
            if (matchedPlayer != null) {
                joueurId = matchedPlayer.getId();
                category = matchedPlayer.getCategorie();
            } else {
                if (JoueurRepository.getInstance().emailInUse(email, null)) {
                    etPlayerEmail.setError(getString(R.string.error_player_email_exists));
                    return;
                }
                String firstName = etPlayerFirstName.getText().toString().trim();
                String lastName = etPlayerLastName.getText().toString().trim();
                String ageValue = etPlayerAge.getText().toString().trim();
                if (firstName.isEmpty() || lastName.isEmpty() || ageValue.isEmpty()) {
                    Toast.makeText(this, R.string.error_player_details_required, Toast.LENGTH_SHORT).show();
                    return;
                }
                int age;
                try {
                    age = Integer.parseInt(ageValue);
                } catch (NumberFormatException e) {
                    etPlayerAge.setError(getString(R.string.error_player_age_invalid));
                    return;
                }
                if (age < 10 || age > 45) {
                    etPlayerAge.setError(getString(R.string.error_player_age_invalid));
                    return;
                }
                if (!isPlayerCategory(category)) {
                    Toast.makeText(this, R.string.error_player_category_required, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (spinnerPlayerPosition.getSelectedItemPosition() == 0) {
                    Toast.makeText(this, R.string.error_player_position_required, Toast.LENGTH_SHORT).show();
                    return;
                }
                String position = spinnerPlayerPosition.getSelectedItem().toString();
                joueurToCreate = new Joueur(UUID.randomUUID().toString(), lastName, firstName, position, age,
                        category, 0, 0, "Inapte", "Droitier", email);
                joueurId = joueurToCreate.getId();
            }
        }

        if (joueurToCreate != null && !JoueurRepository.getInstance().addJoueur(joueurToCreate)) {
            etPlayerEmail.setError(getString(R.string.error_player_email_exists));
            return;
        }

        boolean saved;
        if (editingUsername != null) {
            saved = UserRepository.getInstance().updateUser(editingUsername, selectedRole, category,
                    joueurId, password.isEmpty() ? null : password);
        } else {
            String hashedPassword = PasswordUtils.hashPassword(password);
            User newUser = new User(username, hashedPassword, selectedRole, category, joueurId);
            saved = UserRepository.getInstance().addUser(newUser);
        }
        if (saved) {
            Toast.makeText(this, editingUsername != null
                    ? R.string.msg_compte_updated : R.string.msg_compte_added, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            if (joueurToCreate != null) {
                JoueurRepository.getInstance().removeJoueur(joueurToCreate.getId());
            }
            Toast.makeText(this, R.string.error_account_update, Toast.LENGTH_SHORT).show();
        }
    }

    private void updatePlayerMatch() {
        String email = etPlayerEmail.getText().toString().trim();
        Joueur player = JoueurRepository.getInstance().getJoueurByEmail(email);
        if (player != null) {
            matchedPlayer = player;
            tvPlayerLinkStatus.setText(getString(R.string.player_link_existing, player.getFullName()));
            etPlayerFirstName.setText(player.getPrenom());
            etPlayerLastName.setText(player.getNom());
            etPlayerAge.setText(String.valueOf(player.getAge()));
            setSpinnerSelection(spinnerPlayerPosition, player.getPoste());
            setCategorySelection(player.getCategorie(), accountCategories);
            setPlayerDetailsEnabled(false);
        } else {
            if (matchedPlayer != null) {
                etPlayerFirstName.setText("");
                etPlayerLastName.setText("");
                etPlayerAge.setText("");
            }
            matchedPlayer = null;
            tvPlayerLinkStatus.setText(R.string.player_link_new);
            setPlayerDetailsEnabled(true);
        }
    }

    private void setPlayerDetailsEnabled(boolean enabled) {
        etPlayerFirstName.setEnabled(enabled);
        etPlayerLastName.setEnabled(enabled);
        etPlayerAge.setEnabled(enabled);
        spinnerPlayerPosition.setEnabled(enabled);
        spinnerCategorie.setEnabled(enabled);
    }

    private void setCategorySelection(String category, String[] categories) {
        if (category == null) return;
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equalsIgnoreCase(category)) {
                spinnerCategorie.setSelection(i);
                return;
            }
        }
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        if (value == null || spinner.getAdapter() == null) return;
        for (int i = 0; i < spinner.getAdapter().getCount(); i++) {
            if (value.equalsIgnoreCase(spinner.getAdapter().getItem(i).toString())) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private boolean isPlayerCategory(String category) {
        return "Équipe A".equalsIgnoreCase(category)
                || "Juniors".equalsIgnoreCase(category)
                || "Cadets".equalsIgnoreCase(category);
    }
}

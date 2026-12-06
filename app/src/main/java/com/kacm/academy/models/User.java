/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : User.java
 * Description  : Modèle représentant un utilisateur authentifié
 * Responsable(s) :
 *   - ANAS BABOUIH
 */
package com.kacm.academy.models;

import java.io.Serializable;

public class User implements Serializable {
    private String username;
    private String password;
    private Role role;
    private String category;
    private String joueurId;

    public User(String username, String password, Role role, String category) {
        this(username, password, role, category, null);
    }

    public User(String username, String password, Role role, String category, String joueurId) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.category = category;
        this.joueurId = joueurId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getJoueurId() {
        return joueurId;
    }

    public void setJoueurId(String joueurId) {
        this.joueurId = joueurId;
    }
}

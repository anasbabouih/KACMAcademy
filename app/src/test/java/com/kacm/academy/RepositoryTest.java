/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : RepositoryTest.java
 * Description  : Tests unitaires locaux pour UserRepository (ajout, doublon, protection admin, hachage) et autres repos
 * Responsable(s) :
 *   - ANAS BABOUIH
 *   - WIAME AKOUBRI
 *   - ZAINEB NEFZAOUI
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy;

import com.kacm.academy.data.EntrainementRepository;
import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.data.UserRepository;
import com.kacm.academy.models.Role;
import com.kacm.academy.models.User;
import com.kacm.academy.utils.PasswordUtils;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class RepositoryTest {

    @Before
    public void setUp() {
        UserRepository.getInstance().seedData();
    }

    @Test
    public void testUserAuthenticationValid() {
        UserRepository repo = UserRepository.getInstance();
        User user = repo.authenticate("admin", "admin123");
        assertNotNull("User should authenticate successfully", user);
        assertEquals("admin", user.getUsername());
    }

    @Test
    public void testUserAuthenticationInvalid() {
        UserRepository repo = UserRepository.getInstance();
        User user = repo.authenticate("admin", "wrongpassword");
        assertNull("User authentication should fail with wrong password", user);
    }

    @Test
    public void testAddUserAndAuthenticate() {
        UserRepository repo = UserRepository.getInstance();
        User newUser = new User("prospect1", PasswordUtils.hashPassword("secret123"), Role.PROSPECTEUR, "Détection");
        boolean added = repo.addUser(newUser);
        assertTrue("User should be added successfully", added);

        User authUser = repo.authenticate("prospect1", "secret123");
        assertNotNull("Newly added user should authenticate successfully", authUser);
        assertEquals(Role.PROSPECTEUR, authUser.getRole());
    }

    @Test
    public void testDuplicateUsernameRefused() {
        UserRepository repo = UserRepository.getInstance();
        User dupUser = new User("entraineur", PasswordUtils.hashPassword("newpass"), Role.ENTRAINEUR, "Équipe A");
        boolean added = repo.addUser(dupUser);
        assertFalse("Duplicate username addition must be refused", added);
    }

    @Test
    public void testCannotDeleteAdmin() {
        UserRepository repo = UserRepository.getInstance();
        boolean deleted = repo.removeUser("admin");
        assertFalse("Deleting admin must be refused", deleted);
    }

    @Test
    public void testJoueurRepositorySeed() {
        JoueurRepository repo = JoueurRepository.getInstance();
        assertFalse("Joueur repository should be seeded with data", repo.getJoueurs().isEmpty());
    }

    @Test
    public void testEntrainementRepositorySeed() {
        EntrainementRepository repo = EntrainementRepository.getInstance();
        assertFalse("Entrainement repository should be seeded with data", repo.getEntrainements().isEmpty());
    }
}

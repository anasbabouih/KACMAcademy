/*
 * Projet       : KACM Academy - Kawkab de Marrakech
 * Fichier      : RepositoryTest.java
 * Description  : Tests unitaires locaux pour les repositories, la sécurité de session et les utilitaires
 * Responsable(s) :
 *   - ANAS BABOUIH
 *   - WIAME AKOUBRI
 *   - ZAINEB NEFZAOUI
 *   - ISMAIL LAMRANI
 */
package com.kacm.academy;

import com.kacm.academy.data.EntrainementRepository;
import com.kacm.academy.data.JoueurRepository;
import com.kacm.academy.data.MatchSquadRepository;
import com.kacm.academy.data.PaiementRepository;
import com.kacm.academy.data.PresenceRepository;
import com.kacm.academy.data.UserRepository;
import com.kacm.academy.models.Entrainement;
import com.kacm.academy.models.Joueur;
import com.kacm.academy.models.MatchSquadPlan;
import com.kacm.academy.models.Paiement;
import com.kacm.academy.models.Role;
import com.kacm.academy.models.User;
import com.kacm.academy.utils.PasswordUtils;
import com.kacm.academy.utils.SessionManager;

import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class RepositoryTest {

    @Before
    public void setUp() {
        SessionManager.getInstance().clear();
        UserRepository.getInstance().seedData();
        JoueurRepository.getInstance().seedData();
        EntrainementRepository.getInstance().seedData();
        MatchSquadRepository.getInstance().removePlan("1");
        PaiementRepository.getInstance().seedData();
        PresenceRepository.getInstance().reset();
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
    public void testAddUserWithPlainLongPassword() {
        UserRepository repo = UserRepository.getInstance();
        String longPlainPassword = "this_is_a_very_long_plain_password_over_24_chars";
        User newUser = new User("longpwduser", longPlainPassword, Role.ENTRAINEUR, "Juniors");
        assertTrue(repo.addUser(newUser));

        User authenticated = repo.authenticate("longpwduser", longPlainPassword);
        assertNotNull("Long plain-text passwords must still be hashed and verified", authenticated);
        assertNotEquals(longPlainPassword, authenticated.getPassword());
        assertTrue(PasswordUtils.isSha256Hex(authenticated.getPassword()));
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
        User dupUser = new User("ENTRAINEUR", PasswordUtils.hashPassword("newpass"), Role.ENTRAINEUR, "Équipe A");
        boolean added = repo.addUser(dupUser);
        assertFalse("Duplicate username addition must be refused case-insensitively", added);
    }

    @Test
    public void testCannotDeleteAdminOrCurrentUser() {
        UserRepository repo = UserRepository.getInstance();
        assertFalse("Deleting admin must be refused", repo.removeUser("admin"));

        User coach = repo.authenticate("entraineur", "123456");
        assertNotNull(coach);
        SessionManager.getInstance().setCurrentUser(coach);
        assertFalse("Deleting currently logged-in user must be refused", repo.removeUser("entraineur"));
    }

    @Test
    public void testSessionManagerNoAdminFallbackWhenLoggedOut() {
        SessionManager session = SessionManager.getInstance();
        session.clear();
        assertFalse(session.isLoggedIn());
        assertNull(session.getCurrentRole());
        assertFalse(session.isAdmin());
        assertFalse(session.hasPermission(Role.ADMINISTRATOR));
        assertFalse(session.hasPermission(Role.JOUEUR));
    }

    @Test
    public void testSessionManagerRolePermissions() {
        SessionManager session = SessionManager.getInstance();
        User joueur = new User("joueur", "hash", Role.JOUEUR, "Juniors");
        session.setCurrentUser(joueur);

        assertTrue(session.isLoggedIn());
        assertEquals(Role.JOUEUR, session.getCurrentRole());
        assertFalse(session.isAdmin());
        assertTrue(session.hasPermission(Role.ENTRAINEUR, Role.JOUEUR));
        assertFalse(session.hasPermission(Role.ENTRAINEUR, Role.STAFF_MEDICAL));
    }

    @Test
    public void testJoueurRepositoryFilterAndUpdate() {
        JoueurRepository repo = JoueurRepository.getInstance();
        assertFalse("Joueur repository should be seeded with data", repo.getJoueurs().isEmpty());

        List<Joueur> juniors = repo.filterJoueurs("Juniors", "");
        assertFalse(juniors.isEmpty());
        for (Joueur j : juniors) {
            assertEquals("Juniors", j.getCategorie());
        }

        List<Joueur> search = repo.filterJoueurs("Toutes", "Mehdi");
        assertEquals(1, search.size());
        Joueur mehdi = search.get(0);
        mehdi.setPiedFort("Gaucher");
        repo.updateJoueur(mehdi);
        assertEquals("Gaucher", repo.getJoueurById(mehdi.getId()).getPiedFort());
    }

    @Test
    public void testPlayerAccountLinksByEmailAndTracksCategoryChanges() {
        JoueurRepository players = JoueurRepository.getInstance();
        Joueur player = new Joueur("account-player", "Babouih", "Anas", "Milieu", 17,
                "Juniors", 0, 0, "Inapte", "Droitier", "anas@example.com");
        assertTrue(players.addJoueur(player));
        assertEquals(player, players.getJoueurByEmail(" ANAS@example.com "));

        User account = new User("anas_login", PasswordUtils.hashPassword("secret123"),
                Role.JOUEUR, player.getCategorie(), player.getId());
        assertTrue(UserRepository.getInstance().addUser(account));
        assertEquals(player.getId(), UserRepository.getInstance()
                .getUserByUsername("anas_login").getJoueurId());

        Joueur promotedPlayer = players.getJoueurById(player.getId());
        promotedPlayer.setCategorie("Équipe A");
        players.updateJoueur(promotedPlayer);
        UserRepository.getInstance().updateCategoryForJoueur(player.getId(), "Équipe A");
        assertEquals("Équipe A", UserRepository.getInstance()
                .getUserByUsername("anas_login").getCategory());
    }

    @Test
    public void testPlayerEmailAndAccountLinkMustBeUnique() {
        JoueurRepository players = JoueurRepository.getInstance();
        Joueur first = new Joueur("first-player", "One", "Player", "Milieu", 17,
                "Juniors", 0, 0, "Inapte", "Droitier", "same@example.com");
        assertTrue(players.addJoueur(first));
        assertFalse(players.addJoueur(new Joueur("duplicate-player", "Two", "Player", "Milieu", 17,
                "Juniors", 0, 0, "Inapte", "Droitier", "SAME@example.com")));

        User firstAccount = new User("player_one", "hash", Role.JOUEUR, "Juniors", first.getId());
        User duplicateAccount = new User("player_two", "hash", Role.JOUEUR, "Juniors", first.getId());
        assertTrue(UserRepository.getInstance().addUser(firstAccount));
        assertFalse(UserRepository.getInstance().addUser(duplicateAccount));
    }

    @Test
    public void testExistingPlayerAccountCanBeLinkedAndUpdated() {
        Joueur player = new Joueur("existing-player", "Name", "Anas", "Milieu", 17,
                "Juniors", 0, 0, "Inapte", "Droitier", "existing@example.com");
        assertTrue(JoueurRepository.getInstance().addJoueur(player));

        UserRepository users = UserRepository.getInstance();
        assertTrue(users.updateUser("joueur", Role.JOUEUR, "Juniors", player.getId(), null));
        assertEquals(player.getId(), users.getUserByUsername("joueur").getJoueurId());
        assertTrue(users.updateUser("joueur", Role.JOUEUR, "Équipe A", player.getId(), "newsecret"));
        assertNotNull(users.authenticate("joueur", "newsecret"));
        assertNull(users.authenticate("joueur", "joueur123"));
    }

    @Test
    public void testPaymentsFollowPlayerAfterCategoryChange() {
        JoueurRepository players = JoueurRepository.getInstance();
        Joueur player = players.getJoueursByCategorie("Juniors").get(0);
        Paiement payment = new Paiement("linked-payment", player.getId(), player.getFullName(),
                player.getCategorie(), "Juillet 2026", 350, false);
        PaiementRepository.getInstance().addPaiement(payment);

        player.setCategorie("Équipe A");
        players.updateJoueur(player);

        List<Paiement> pending = PaiementRepository.getInstance().getPaiementsFiltered("En attente");
        Paiement refreshed = null;
        for (Paiement item : pending) {
            if ("linked-payment".equals(item.getId())) {
                refreshed = item;
                break;
            }
        }
        assertNotNull(refreshed);
        assertEquals("Équipe A", refreshed.getCategorie());
    }

    @Test
    public void testEntrainementRepositoryUpdateAndRemove() {
        EntrainementRepository repo = EntrainementRepository.getInstance();
        List<Entrainement> list = repo.getEntrainements();
        assertFalse("Entrainement repository should be seeded with data", list.isEmpty());

        Entrainement first = list.get(0);
        first.setTitre("Match Amical Modifié");
        repo.updateEntrainement(first);
        assertEquals("Match Amical Modifié", repo.getEntrainementById(first.getId()).getTitre());

        int before = repo.getEntrainements().size();
        repo.removeEntrainement(first.getId());
        assertEquals(before - 1, repo.getEntrainements().size());
    }

    @Test
    public void testMatchSquadRequiresExactCountsAndUniquePlayers() {
        JoueurRepository players = JoueurRepository.getInstance();
        List<Joueur> matchPlayers = players.getJoueursByCategorie("Équipe A");
        for (int i = matchPlayers.size(); i < 16; i++) {
            Joueur player = new Joueur("squad-player-" + i, "Player" + i, "Test", "Défenseur",
                    20, "Équipe A", 0, 0, "Apte");
            assertTrue(players.addJoueur(player));
        }
        matchPlayers = players.getJoueursByCategorie("Équipe A");

        List<String> startingIds = new java.util.ArrayList<>();
        List<String> substituteIds = new java.util.ArrayList<>();
        for (int i = 0; i < 11; i++) {
            startingIds.add(matchPlayers.get(i).getId());
        }
        for (int i = 11; i < 16; i++) {
            substituteIds.add(matchPlayers.get(i).getId());
        }

        MatchSquadRepository repository = MatchSquadRepository.getInstance();
        MatchSquadPlan validPlan = new MatchSquadPlan("1", startingIds, substituteIds);
        assertTrue(repository.savePlan(validPlan));
        assertEquals(11, repository.getPlan("1").getStartingPlayerIds().size());
        assertEquals(5, repository.getPlan("1").getSubstitutePlayerIds().size());

        List<String> duplicateBench = new java.util.ArrayList<>(substituteIds);
        duplicateBench.set(0, startingIds.get(0));
        assertFalse(repository.savePlan(new MatchSquadPlan("1", startingIds, duplicateBench)));
        assertFalse(repository.savePlan(new MatchSquadPlan("1", startingIds.subList(0, 10), substituteIds)));

        List<String> wrongCategoryBench = new java.util.ArrayList<>(substituteIds);
        wrongCategoryBench.set(0, players.getJoueursByCategorie("Cadets").get(0).getId());
        assertFalse(repository.savePlan(new MatchSquadPlan("1", startingIds, wrongCategoryBench)));

        EntrainementRepository.getInstance().removeEntrainement("1");
        assertNull(repository.getPlan("1"));
    }

    @Test
    public void testPaiementRepositoryTotalsAndToggle() {
        PaiementRepository repo = PaiementRepository.getInstance();
        int initialPaid = repo.getTotalEncaisseMad();
        int initialPending = repo.getTotalEnAttenteMad();
        assertTrue(initialPaid > 0);
        assertTrue(initialPending > 0);

        List<Paiement> pending = repo.getPaiementsFiltered("En attente");
        assertFalse(pending.isEmpty());
        Paiement firstPending = pending.get(0);
        repo.toggleStatut(firstPending.getId());

        assertEquals(initialPaid + firstPending.getMontantMad(), repo.getTotalEncaisseMad());
        assertEquals(initialPending - firstPending.getMontantMad(), repo.getTotalEnAttenteMad());
    }

    @Test
    public void testPresenceRepositoryDefaultAndSave() {
        PresenceRepository presenceRepo = PresenceRepository.getInstance();
        Joueur apte = new Joueur("j1", "Nom", "Prenom", "Milieu", 20, "Équipe A", 1, 0, "Apte");
        Joueur blesse = new Joueur("j2", "Nom2", "Prenom2", "Milieu", 20, "Équipe A", 1, 0, "En rééducation");

        assertTrue(presenceRepo.isPresent(apte));
        assertFalse(presenceRepo.isPresent(blesse));

        presenceRepo.savePresences(Collections.singletonList("j2"));
        assertFalse(presenceRepo.isPresent(apte));
        assertTrue(presenceRepo.isPresent(blesse));
    }
}

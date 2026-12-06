package com.kacm.academy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.kacm.academy.models.Permission;
import com.kacm.academy.models.Role;
import com.kacm.academy.models.User;
import com.kacm.academy.utils.SessionManager;

import org.junit.After;
import org.junit.Test;

public class PermissionTest {

    @After
    public void clearSession() {
        SessionManager.getInstance().clear();
    }

    @Test
    public void rolePermissionsSeparateMedicalAndFinancialActions() {
        assertTrue(Role.ADMINISTRATOR.hasPermission(Permission.VIEW_FINANCIAL_STATS));
        assertTrue(Role.ENTRAINEUR.hasPermission(Permission.TAKE_ATTENDANCE));
        assertTrue(Role.ENTRAINEUR.hasPermission(Permission.MANAGE_MATCH_SQUADS));
        assertFalse(Role.ENTRAINEUR.hasPermission(Permission.EDIT_MEDICAL_STATUS));
        assertTrue(Role.STAFF_MEDICAL.hasPermission(Permission.EDIT_MEDICAL_STATUS));
        assertFalse(Role.STAFF_MEDICAL.hasPermission(Permission.TAKE_ATTENDANCE));
        assertFalse(Role.PROSPECTEUR.hasPermission(Permission.EDIT_PLAYERS));
        assertFalse(Role.PROSPECTEUR.hasPermission(Permission.MANAGE_MATCH_SQUADS));
    }

    @Test
    public void categoryAccessIsScopedToAssignedCoachCategory() {
        SessionManager session = SessionManager.getInstance();
        session.setCurrentUser(new User("coach", "", Role.ENTRAINEUR, "Juniors"));

        assertTrue(session.canAccessCategory("Juniors"));
        assertFalse(session.canAccessCategory("Cadets"));
    }

    @Test
    public void prospecteurCanReadPlayersWithoutCategoryAssignment() {
        SessionManager session = SessionManager.getInstance();
        session.setCurrentUser(new User("scout", "", Role.PROSPECTEUR, "Détection & Scouting"));

        assertTrue(session.canAccessCategory("Cadets"));
    }
}

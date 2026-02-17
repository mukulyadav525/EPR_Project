package edu.univ.erp.auth;

import edu.univ.erp.domain.UserAccount;

public final class SessionContext {

    private static volatile UserAccount CURRENT_USER;

    public static void setCurrentUser(UserAccount userAccount) {
        CURRENT_USER = userAccount;
    }

    public static UserAccount getCurrentUser() {
        return CURRENT_USER;
    }

    public static boolean isLoggedIn() {
        return CURRENT_USER != null;
    }

    public static void clear() {
        CURRENT_USER = null;
    }

    public static String getCurrentRole() {

        return (CURRENT_USER != null) ? CURRENT_USER.getRole() : null;
    }

    public static boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(getCurrentRole());
    }

    public static boolean isInstructor() {
        return "INSTRUCTOR".equalsIgnoreCase(getCurrentRole());
    }

    public static boolean isStudent() {
        return "STUDENT".equalsIgnoreCase(getCurrentRole());
    }
}

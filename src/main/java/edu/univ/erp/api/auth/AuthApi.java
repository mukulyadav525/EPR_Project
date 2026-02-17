package edu.univ.erp.api.auth;

import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.auth.AuthService;
import edu.univ.erp.domain.UserAccount;

public class AuthApi {

    private final AuthService authService = new AuthService();

    public ApiResponse<UserAccount> login(String username, String password) {
        if (username == null || password == null
                || username.isBlank() || password.isBlank()) {
            return ApiResponse.fail("Username and password must not be empty.");
        }

        try {
            String normalizedUsername = username.trim();
            UserAccount userAccount = authService.login(normalizedUsername, password);

            if (userAccount == null) {
                return ApiResponse.fail("Incorrect username or password.");
            }

            return ApiResponse.ok(userAccount);

        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.fail("Login error: " + e.getMessage());
        }
    }

    public ApiResponse<Void> changePassword(String oldPassword, String newPassword) {
        edu.univ.erp.domain.UserAccount currentUser = edu.univ.erp.auth.SessionContext.getCurrentUser();
        if (currentUser == null) {
            return ApiResponse.fail("No user logged in.");
        }

        try {
            String error = authService.changePassword(currentUser.getUserId(), oldPassword, newPassword);
            if (error != null) {
                return ApiResponse.fail(error);
            }
            return ApiResponse.ok(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.fail("Change password error: " + e.getMessage());
        }
    }
}

package com.example.safebuddyproject.data;

import android.content.Context;

import com.example.safebuddyproject.data.model.LoggedInUser;
import com.example.safebuddyproject.data.model.UserProfile;

import java.io.IOException;

/**
 * Class that handles authentication w/ login credentials and retrieves user information.
 */
public class LoginDataSource {

    private final Context context;

    public LoginDataSource(Context context) {
        this.context = context != null ? context.getApplicationContext() : null;
    }

    public Result<LoggedInUser> login(String username, String password) {
        try {
            if (context != null && UserManager.validateLogin(context, username, password)) {
                UserProfile profile = UserManager.getLoggedInUserProfile(context);
                String displayName = (profile != null && profile.getFullName() != null)
                        ? profile.getFullName() : username;
                LoggedInUser user = new LoggedInUser(username, displayName);
                return new Result.Success<>(user);
            } else {
                return new Result.Error(new IOException("Invalid email or password. Please register first if you don't have an account."));
            }
        } catch (Exception e) {
            return new Result.Error(new IOException("Error logging in", e));
        }
    }

    public void logout() {
        if (context != null) {
            UserManager.logout(context);
        }
    }
}

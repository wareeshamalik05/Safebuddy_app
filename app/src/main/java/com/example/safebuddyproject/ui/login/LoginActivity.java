package com.example.safebuddyproject.ui.login;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.safebuddyproject.DashboardActivity;
import com.example.safebuddyproject.R;
import com.example.safebuddyproject.data.UserManager;
import com.example.safebuddyproject.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {

    private LoginViewModel loginViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Registered and logged-in users bypass the login screen completely!
        if (UserManager.isLoggedIn(this)) {
            Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        EdgeToEdge.enable(this);

        ActivityLoginBinding binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Handle system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize ViewModel with Context
        loginViewModel = new ViewModelProvider(this, new LoginViewModelFactory(this)).get(LoginViewModel.class);

        // Connect XML views with Java
        final EditText emailEditText = binding.etEmail;
        final EditText passwordEditText = binding.etPassword;
        final Button loginButton = binding.btnLogin;

        // Observe login form validation
        loginViewModel.getLoginFormState().observe(this, state -> {
            if (state == null) {
                return;
            }

            loginButton.setEnabled(state.isDataValid());

            if (state.getUsernameError() != null) {
                emailEditText.setError(getString(state.getUsernameError()));
            }

            if (state.getPasswordError() != null) {
                passwordEditText.setError(getString(state.getPasswordError()));
            }
        });

        // Observe login result
        loginViewModel.getLoginResult().observe(this, result -> {
            if (result == null) {
                return;
            }

            if (result.getError() != null) {
                showLoginFailed(result.getError());
            }

            if (result.getSuccess() != null) {
                updateUiWithUser(result.getSuccess());
                Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                setResult(Activity.RESULT_OK);
                finish();
            }
        });

        // Validate email and password as the user types
        TextWatcher afterTextChangedListener = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                loginViewModel.loginDataChanged(
                        emailEditText.getText().toString(),
                        passwordEditText.getText().toString()
                );
            }
        };

        emailEditText.addTextChangedListener(afterTextChangedListener);
        passwordEditText.addTextChangedListener(afterTextChangedListener);

        // Allow login from the keyboard
        passwordEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                loginViewModel.login(
                        emailEditText.getText().toString(),
                        passwordEditText.getText().toString()
                );
                return true;
            }
            return false;
        });

        // Login button click
        loginButton.setOnClickListener(v -> loginViewModel.login(
                emailEditText.getText().toString(),
                passwordEditText.getText().toString()
        ));

        // Forgot Password click -> open ForgotPasswordActivity
        binding.tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });

        // Create Account Button click -> open RegisterActivity
        binding.btnGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Sign Up Link click -> open RegisterActivity
        binding.tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void updateUiWithUser(LoggedInUserView model) {
        String welcome = getString(R.string.welcome) + model.getDisplayName();
        Toast.makeText(getApplicationContext(), welcome, Toast.LENGTH_LONG).show();
    }

    private void showLoginFailed(@StringRes Integer errorString) {
        Toast.makeText(getApplicationContext(), errorString, Toast.LENGTH_SHORT).show();
    }
}

package com.example.fitzonegym;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Login screen: checks the username and password against the users table
public class LoginActivity extends AppCompatActivity {
    EditText edtUsername, edtPassword;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        db = new DatabaseHelper(this);
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);

        // Login button
        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String username = edtUsername.getText().toString().trim();
            String password = edtPassword.getText().toString();

            // Input validation
            if (username.isEmpty()) {
                edtUsername.setError("Enter your username");
                return;
            }
            if (password.isEmpty()) {
                edtPassword.setError("Enter your password");
                return;
            }

            String role = db.checkLogin(username, password);
            if (role == null) {
                Toast.makeText(this, "Invalid username or password",
                        Toast.LENGTH_SHORT).show();
            } else if (role.equals("admin")) {
                // Administrator opens the Admin screen
                startActivity(new Intent(this, AdminActivity.class));
                finish();
            } else {
                // Normal member opens the Transaction screen
                startActivity(new Intent(this, TransactionActivity.class));
                finish();
            }
        });

        // Register button opens the Register screen
        findViewById(R.id.btnRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        // Reset button clears the fields
        findViewById(R.id.btnReset).setOnClickListener(v -> {
            edtUsername.setText("");
            edtPassword.setText("");
            edtUsername.setError(null);
            edtPassword.setError(null);
        });

        // Close button exits the application
        findViewById(R.id.btnClose).setOnClickListener(v -> finishAffinity());
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}

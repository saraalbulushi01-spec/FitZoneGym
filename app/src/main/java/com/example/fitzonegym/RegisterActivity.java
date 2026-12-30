package com.example.fitzonegym;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Register screen: creates a new member account in the users table
public class RegisterActivity extends AppCompatActivity {
    EditText edtFullName, edtNewUsername, edtNewPassword, edtConfirmPassword;
    CheckBox chkTerms;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        db = new DatabaseHelper(this);
        edtFullName = findViewById(R.id.edtFullName);
        edtNewUsername = findViewById(R.id.edtNewUsername);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        chkTerms = findViewById(R.id.chkTerms);

        findViewById(R.id.btnCreate).setOnClickListener(v -> {
            if (!validateFields()) return;
            boolean ok = db.insertUser(
                    edtFullName.getText().toString().trim(),
                    edtNewUsername.getText().toString().trim(),
                    edtNewPassword.getText().toString());
            if (ok) {
                Toast.makeText(this, "Registration Successful",
                        Toast.LENGTH_SHORT).show();
                finish(); // go back to the Login screen
            } else {
                Toast.makeText(this, "Registration Failed",
                        Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnRegReset).setOnClickListener(v -> clearFields());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    // Input validation for the register form
    private boolean validateFields() {
        String fullName = edtFullName.getText().toString().trim();
        String username = edtNewUsername.getText().toString().trim();
        String password = edtNewPassword.getText().toString();
        String confirm = edtConfirmPassword.getText().toString();

        if (fullName.isEmpty()) {
            edtFullName.setError("Enter your full name");
            return false;
        }
        if (username.length() < 4) {
            edtNewUsername.setError("Username must have at least 4 characters");
            return false;
        }
        if (db.usernameExists(username)) {
            edtNewUsername.setError("Username already used");
            return false;
        }
        if (password.length() < 6) {
            edtNewPassword.setError("Password must have at least 6 characters");
            return false;
        }
        if (!password.equals(confirm)) {
            edtConfirmPassword.setError("Passwords do not match");
            return false;
        }
        if (!chkTerms.isChecked()) {
            Toast.makeText(this, "Please accept the club rules",
                    Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void clearFields() {
        edtFullName.setText("");
        edtNewUsername.setText("");
        edtNewPassword.setText("");
        edtConfirmPassword.setText("");
        chkTerms.setChecked(false);
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}

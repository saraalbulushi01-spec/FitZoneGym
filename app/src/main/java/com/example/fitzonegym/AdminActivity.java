package com.example.fitzonegym;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Admin screen: INSERT, UPDATE, DELETE and REPORT VIEW for member records
public class AdminActivity extends AppCompatActivity {
    EditText edtSearchId, edtName, edtPhone, edtAge;
    Spinner spnPlan;
    TextView txtResult;
    DatabaseHelper db;
    boolean newMode = false; // true after the New button is pressed

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);
        db = new DatabaseHelper(this);
        edtSearchId = findViewById(R.id.edtSearchId);
        edtName = findViewById(R.id.edtName);
        edtPhone = findViewById(R.id.edtPhone);
        edtAge = findViewById(R.id.edtAge);
        spnPlan = findViewById(R.id.spnPlan);
        txtResult = findViewById(R.id.txtResult);

        // All member fields are disabled when the screen opens
        setFieldsEnabled(false);

        // SEARCH: show one member (fields stay disabled)
        findViewById(R.id.btnSearch).setOnClickListener(v -> {
            if (!validateId()) return;
            Cursor cursor = db.getMember(edtSearchId.getText().toString().trim());
            if (cursor.moveToFirst()) {
                edtName.setText(cursor.getString(1));
                edtPhone.setText(cursor.getString(2));
                edtAge.setText(String.valueOf(cursor.getInt(3)));
                selectPlan(cursor.getString(4));
                setFieldsEnabled(false);
                newMode = false;
                Toast.makeText(this, "Member Found", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Member ID Not Found",
                        Toast.LENGTH_SHORT).show();
            }
            cursor.close();
        });

        // NEW: enable the empty fields so a new member can be typed
        findViewById(R.id.btnNew).setOnClickListener(v -> {
            clearFields();
            setFieldsEnabled(true);
            newMode = true;
            edtName.requestFocus();
            Toast.makeText(this, "Enter the new member details",
                    Toast.LENGTH_SHORT).show();
        });

        // INSERT: save the new member in the database
        findViewById(R.id.btnInsert).setOnClickListener(v -> {
            if (!newMode) {
                Toast.makeText(this, "Press New first", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!validateFields()) return;
            boolean ok = db.insertMember(
                    edtName.getText().toString().trim(),
                    edtPhone.getText().toString().trim(),
                    Integer.parseInt(edtAge.getText().toString()),
                    spnPlan.getSelectedItem().toString());
            finishOperation(ok, "Member Inserted Successfully", "Insertion Failed");
        });

        // EDIT: enable the fields of the searched member so they can be changed
        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            if (newMode || edtName.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, "Search a member first",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            setFieldsEnabled(true);
            Toast.makeText(this, "Change the details and press Update",
                    Toast.LENGTH_SHORT).show();
        });

        // UPDATE: save the changed details in the database
        findViewById(R.id.btnUpdate).setOnClickListener(v -> {
            if (newMode || !edtName.isEnabled()) {
                Toast.makeText(this, "Search a member and press Edit first",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            if (!validateId() || !validateFields()) return;
            boolean ok = db.updateMember(
                    edtSearchId.getText().toString().trim(),
                    edtName.getText().toString().trim(),
                    edtPhone.getText().toString().trim(),
                    Integer.parseInt(edtAge.getText().toString()),
                    spnPlan.getSelectedItem().toString());
            finishOperation(ok, "Member Updated Successfully", "Member ID Not Found");
        });

        // DELETE: remove the member with this ID from the database
        findViewById(R.id.btnDelete).setOnClickListener(v -> {
            if (!validateId()) return;
            boolean ok = db.deleteMember(edtSearchId.getText().toString().trim());
            finishOperation(ok, "Member Deleted Successfully", "Member ID Not Found");
        });

        // REPORT VIEW: show all members
        findViewById(R.id.btnView).setOnClickListener(v -> viewData());

        // RESET: remove everything from the fields
        findViewById(R.id.btnReset).setOnClickListener(v -> {
            clearFields();
            setFieldsEnabled(false);
            newMode = false;
            txtResult.setText("Member Records");
        });

        // CLOSE: exit the application
        findViewById(R.id.btnClose).setOnClickListener(v -> finishAffinity());
    }

    // Shows a message, and after success clears the form and shows all members
    private void finishOperation(boolean ok, String success, String failure) {
        Toast.makeText(this, ok ? success : failure, Toast.LENGTH_SHORT).show();
        if (ok) {
            clearFields();
            setFieldsEnabled(false);
            newMode = false;
            viewData();
        }
    }

    // Reads all members from the database and shows them as text
    private void viewData() {
        StringBuilder data = new StringBuilder();
        try (Cursor cursor = db.getAllMembers()) {
            while (cursor.moveToNext()) {
                data.append("ID: ").append(cursor.getInt(0))
                    .append("\nName: ").append(cursor.getString(1))
                    .append("\nPhone: ").append(cursor.getString(2))
                    .append("\nAge: ").append(cursor.getInt(3))
                    .append("\nPlan: ").append(cursor.getString(4))
                    .append("\n------------------------\n");
            }
        }
        txtResult.setText(data.length() == 0 ?
                "No Records Found" : data.toString());
    }

    private void setFieldsEnabled(boolean enabled) {
        edtName.setEnabled(enabled);
        edtPhone.setEnabled(enabled);
        edtAge.setEnabled(enabled);
        spnPlan.setEnabled(enabled);
    }

    private void clearFields() {
        edtSearchId.setText("");
        edtName.setText("");
        edtPhone.setText("");
        edtAge.setText("");
        spnPlan.setSelection(0);
    }

    // Selects the plan name in the Spinner
    private void selectPlan(String plan) {
        String[] plans = getResources().getStringArray(R.array.plans);
        for (int i = 0; i < plans.length; i++) {
            if (plans[i].equals(plan)) {
                spnPlan.setSelection(i);
            }
        }
    }

    // Input validation: member ID must be a positive number
    private boolean validateId() {
        try {
            if (Integer.parseInt(edtSearchId.getText().toString().trim()) > 0)
                return true;
        } catch (NumberFormatException e) {
            // Empty or invalid ID
        }
        edtSearchId.setError("Enter a valid Member ID");
        return false;
    }

    // Input validation: name, phone (8 digits) and age (14 to 80)
    private boolean validateFields() {
        String name = edtName.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        if (name.length() < 3) {
            edtName.setError("Enter the member name (at least 3 letters)");
            return false;
        }
        if (!phone.matches("[0-9]{8}")) {
            edtPhone.setError("Enter an 8-digit phone number");
            return false;
        }
        try {
            int age = Integer.parseInt(edtAge.getText().toString().trim());
            if (age >= 14 && age <= 80) return true;
        } catch (NumberFormatException e) {
            // Empty or invalid age
        }
        edtAge.setError("Enter age from 14 to 80");
        return false;
    }

    // Options menu (Transactions and Logout)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.admin_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.transaction_item) {
            startActivity(new Intent(this, TransactionActivity.class));
        } else if (id == R.id.logout_item) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}

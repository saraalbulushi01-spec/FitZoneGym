package com.example.fitzonegym;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

// Transaction screen: calculates and saves the membership payment
public class TransactionActivity extends AppCompatActivity {
    EditText edtMemberId, edtMonths;
    TextView txtPlan, txtTotal, txtResult;
    DatabaseHelper db;
    double total = 0; // result of the last calculation

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction);
        db = new DatabaseHelper(this);
        edtMemberId = findViewById(R.id.edtMemberId);
        edtMonths = findViewById(R.id.edtMonths);
        txtPlan = findViewById(R.id.txtPlan);
        txtTotal = findViewById(R.id.txtTotal);
        txtResult = findViewById(R.id.txtResult);

        // CALCULATE: Total Amount = Months x Monthly Fee
        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate());

        // SAVE PAYMENT: calculate again, then INSERT the payment
        findViewById(R.id.btnSave).setOnClickListener(v -> {
            if (!calculate()) return;
            boolean ok = db.insertPayment(
                    Integer.parseInt(edtMemberId.getText().toString().trim()),
                    Integer.parseInt(edtMonths.getText().toString().trim()),
                    total);
            Toast.makeText(this, ok ? "Payment Saved Successfully" : "Payment Failed",
                    Toast.LENGTH_SHORT).show();
            if (ok) viewPayments();
        });

        // REPORT VIEW: show all payments
        findViewById(R.id.btnReport).setOnClickListener(v -> viewPayments());

        // RESET: remove everything from the fields
        findViewById(R.id.btnReset).setOnClickListener(v -> {
            edtMemberId.setText("");
            edtMonths.setText("");
            edtMemberId.setError(null);
            edtMonths.setError(null);
            txtPlan.setText("Plan: -");
            txtTotal.setText("Total Amount: 0.00 OMR");
            txtResult.setText("Payment Records");
            total = 0;
        });

        // CLOSE: exit the application
        findViewById(R.id.btnClose).setOnClickListener(v -> finishAffinity());
    }

    // Validates the input and calculates the total. Returns false if there is an error.
    private boolean calculate() {
        String idText = edtMemberId.getText().toString().trim();
        if (idText.isEmpty()) {
            edtMemberId.setError("Enter the Member ID");
            return false;
        }

        int months = 0;
        try {
            months = Integer.parseInt(edtMonths.getText().toString().trim());
        } catch (NumberFormatException e) {
            // Empty months stays 0
        }
        if (months < 1 || months > 24) {
            edtMonths.setError("Enter months from 1 to 24");
            return false;
        }

        // Find the member and read the plan
        Cursor cursor = db.getMember(idText);
        if (!cursor.moveToFirst()) {
            cursor.close();
            edtMemberId.setError("Member ID Not Found");
            return false;
        }
        String plan = cursor.getString(4);
        cursor.close();

        // Monthly fee in OMR for each plan
        int fee;
        if (plan.equals("Basic")) {
            fee = 10;
        } else if (plan.equals("Standard")) {
            fee = 20;
        } else {
            fee = 30;
        }

        total = months * fee;
        if (months >= 6) {
            total = total * 0.90; // 10% discount for 6 months or more
        }

        txtPlan.setText("Plan: " + plan + " (" + fee + " OMR per month)");
        txtTotal.setText("Total Amount: " +
                String.format(Locale.US, "%.2f", total) + " OMR");
        return true;
    }

    // Reads all payments (joined with the member name) and shows them
    private void viewPayments() {
        StringBuilder data = new StringBuilder();
        try (Cursor cursor = db.getAllPayments()) {
            while (cursor.moveToNext()) {
                data.append("Payment ID: ").append(cursor.getInt(0))
                    .append("\nMember: ").append(cursor.getString(1))
                    .append("\nMonths: ").append(cursor.getInt(2))
                    .append("\nTotal: ")
                    .append(String.format(Locale.US, "%.2f", cursor.getDouble(3)))
                    .append(" OMR")
                    .append("\n------------------------\n");
            }
        }
        txtResult.setText(data.length() == 0 ?
                "No Payments Found" : data.toString());
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}

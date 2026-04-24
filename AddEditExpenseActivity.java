package com.example.expensetrackersqlite;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditExpenseActivity extends AppCompatActivity {

    private EditText etName, etAmount, etDate;
    private Spinner spCategory;
    private Button btnSave;

    private int editId = -1;

    private final String[] categories = {
            "Food",
            "Transportation",
            "Utilities",
            "Entertainment",
            "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_expense);

        etName = findViewById(R.id.etName);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        spCategory = findViewById(R.id.spCategory);
        btnSave = findViewById(R.id.btnSave);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("expense")) {
            Expense expense = (Expense) intent.getSerializableExtra("expense");

            if (expense != null) {
                editId = expense.getId();
                etName.setText(expense.getName());
                etAmount.setText(String.valueOf(expense.getAmount()));
                etDate.setText(expense.getDate());

                for (int i = 0; i < categories.length; i++) {
                    if (categories[i].equals(expense.getCategory())) {
                        spCategory.setSelection(i);
                        break;
                    }
                }
            }
        }

        btnSave.setOnClickListener(v -> saveExpense());
    }

    private void saveExpense() {
        String name = etName.getText().toString().trim();
        String amountText = etAmount.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String category = spCategory.getSelectedItem().toString();

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter the expense name.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amountText.isEmpty()) {
            Toast.makeText(this, "Please enter the amount.", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                Toast.makeText(this, "Amount must be greater than 0.", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid amount.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (date.isEmpty()) {
            Toast.makeText(this, "Please enter the date.", Toast.LENGTH_SHORT).show();
            return;
        }

        Expense expense;
        if (editId == -1) {
            expense = new Expense(name, amount, date, category);
        } else {
            expense = new Expense(editId, name, amount, date, category);
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra("expense", expense);

        setResult(RESULT_OK, resultIntent);
        finish();
    }
}
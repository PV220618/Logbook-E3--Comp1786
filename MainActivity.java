package com.example.expensetrackersqlite;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements ExpenseAdapter.OnExpenseActionListener {

    private RecyclerView recyclerExpenses;
    private Button btnAddExpense;

    private final ArrayList<Expense> expenseList = new ArrayList<>();
    private ExpenseAdapter expenseAdapter;
    private DatabaseHelper databaseHelper;

    private final ActivityResultLauncher<Intent> addEditLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            Expense expense = (Expense) result.getData().getSerializableExtra("expense");

                            if (expense != null) {
                                if (expense.getId() == 0) {
                                    long id = databaseHelper.insertExpense(expense);
                                    if (id != -1) {
                                        Toast.makeText(this, "Expense added successfully.", Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    int rows = databaseHelper.updateExpense(expense);
                                    if (rows > 0) {
                                        Toast.makeText(this, "Expense updated successfully.", Toast.LENGTH_SHORT).show();
                                    }
                                }
                                loadExpenses();
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerExpenses = findViewById(R.id.recyclerExpenses);
        btnAddExpense = findViewById(R.id.btnAddExpense);

        databaseHelper = new DatabaseHelper(this);

        setupRecyclerView();
        loadExpenses();

        btnAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditExpenseActivity.class);
            addEditLauncher.launch(intent);
        });
    }

    private void setupRecyclerView() {
        expenseAdapter = new ExpenseAdapter(expenseList, this);
        recyclerExpenses.setLayoutManager(new LinearLayoutManager(this));
        recyclerExpenses.setAdapter(expenseAdapter);
    }

    private void loadExpenses() {
        expenseList.clear();
        expenseList.addAll(databaseHelper.getAllExpenses());
        expenseAdapter.notifyDataSetChanged();
    }

    @Override
    public void onEdit(int position) {
        Intent intent = new Intent(MainActivity.this, AddEditExpenseActivity.class);
        intent.putExtra("expense", expenseList.get(position));
        addEditLauncher.launch(intent);
    }

    @Override
    public void onDelete(int position) {
        Expense expense = expenseList.get(position);
        int rows = databaseHelper.deleteExpense(expense.getId());

        if (rows > 0) {
            Toast.makeText(this, "Expense deleted successfully.", Toast.LENGTH_SHORT).show();
            loadExpenses();
        }
    }
}
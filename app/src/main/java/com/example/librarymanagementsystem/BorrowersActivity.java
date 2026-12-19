package com.example.librarymanagementsystem;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class BorrowersActivity extends AppCompatActivity {

    private RecyclerView recyclerBorrowers;
    private EditText etSearchBorrower;

    private BorrowerAdapter borrowerAdapter;
    private ArrayList<Borrower> borrowerList;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_borrowers);

        // Connect XML
        recyclerBorrowers = findViewById(R.id.recyclerBorrowers);
        etSearchBorrower = findViewById(R.id.etSearchBorrower);

        // Firebase
        db = FirebaseFirestore.getInstance();

        // List
        borrowerList = new ArrayList<>();

        // RecyclerView
        recyclerBorrowers.setLayoutManager(
                new LinearLayoutManager(this)
        );

        borrowerAdapter = new BorrowerAdapter(borrowerList);

        recyclerBorrowers.setAdapter(borrowerAdapter);

        // Load borrowers
        loadBorrowers();

        // Search
        etSearchBorrower.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                borrowerAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadBorrowers() {

        db.collection("issued_books")
                .whereEqualTo("status", "Issued")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    borrowerList.clear();

                    for (DocumentSnapshot document :
                            queryDocumentSnapshots) {

                        Borrower borrower =
                                document.toObject(Borrower.class);

                        if (borrower != null) {

                            borrower.setId(
                                    document.getId()
                            );

                            borrowerList.add(borrower);
                        }
                    }

                    borrowerAdapter.updateList(
                            borrowerList
                    );

                    if (borrowerList.isEmpty()) {

                        Toast.makeText(
                                BorrowersActivity.this,
                                "No borrowers found",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            BorrowersActivity.this,
                            "Error loading borrowers: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
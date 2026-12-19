package com.example.librarymanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class DashboardActivity extends AppCompatActivity {

    private Button btnBooks;
    private Button btnMembers;
    private Button btnBorrowers;

    private Button btnAddBook;
    private Button btnAddMember;
    private Button btnIssueBook;
    private Button btnReturnBook;
    private Button btnLogout;

    private TextView tvTotalBorrowed;
    private TextView tvTotalBooks;
    private TextView tvTotalMembers;

    private TextView tvBookName;
    private TextView tvBookAvailability;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_dashboard);

        db = FirebaseFirestore.getInstance();

        // Buttons
        btnBooks = findViewById(R.id.btnBooks);
        btnMembers = findViewById(R.id.btnMembers);
        btnBorrowers = findViewById(R.id.btnBorrowers);

        btnAddBook = findViewById(R.id.btnAddBook);
        btnAddMember = findViewById(R.id.btnAddMember);
        btnIssueBook = findViewById(R.id.btnIssueBook);
        btnReturnBook = findViewById(R.id.btnReturnBook);
        btnLogout = findViewById(R.id.btnLogout);

        // Dashboard TextViews
        tvTotalBorrowed = findViewById(
                R.id.tvTotalBorrowed
        );

        tvTotalBooks = findViewById(
                R.id.tvTotalBooks
        );

        tvTotalMembers = findViewById(
                R.id.tvTotalMembers
        );

        tvBookName = findViewById(
                R.id.tvBookName
        );

        tvBookAvailability = findViewById(
                R.id.tvBookAvailability
        );

        // Load data
        loadTotalBooks();
        loadTotalMembers();
        loadBorrowedCount();
        loadLatestBook();

        // Books
        btnBooks.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    BooksActivity.class
            );

            startActivity(intent);
        });

        // Members
        btnMembers.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    MembersActivity.class
            );

            startActivity(intent);
        });

        // Borrowers
        btnBorrowers.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    BorrowersActivity.class
            );

            startActivity(intent);
        });

        // Add Book
        btnAddBook.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    AddBookActivity.class
            );

            startActivity(intent);
        });

        // Add Member
        btnAddMember.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    MemberActivity.class
            );

            startActivity(intent);
        });

        // Issue Book
        btnIssueBook.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    IssueBookActivity.class
            );

            startActivity(intent);
        });

        // Return Book
        btnReturnBook.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    ReturnBookActivity.class
            );

            startActivity(intent);
        });

        // Logout
        btnLogout.setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            Toast.makeText(
                    DashboardActivity.this,
                    "Logged out successfully",
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(
                    DashboardActivity.this,
                    MainActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
        });
    }

    private void loadTotalBooks() {

        db.collection("books")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    int totalBooks =
                            queryDocumentSnapshots.size();

                    tvTotalBooks.setText(
                            String.valueOf(totalBooks)
                    );
                })
                .addOnFailureListener(e ->
                        tvTotalBooks.setText("0")
                );
    }

    private void loadTotalMembers() {

        db.collection("members")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    int totalMembers =
                            queryDocumentSnapshots.size();

                    tvTotalMembers.setText(
                            String.valueOf(totalMembers)
                    );
                })
                .addOnFailureListener(e ->
                        tvTotalMembers.setText("0")
                );
    }

    private void loadBorrowedCount() {

        db.collection("issued_books")
                .whereEqualTo(
                        "status",
                        "Issued"
                )
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    int borrowedBooks =
                            queryDocumentSnapshots.size();

                    tvTotalBorrowed.setText(
                            String.valueOf(borrowedBooks)
                    );
                })
                .addOnFailureListener(e ->
                        tvTotalBorrowed.setText("0")
                );
    }

    private void loadLatestBook() {

        db.collection("books")
                .orderBy(
                        "title",
                        com.google.firebase.firestore.Query.Direction.ASCENDING
                )
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    if (queryDocumentSnapshots.isEmpty()) {

                        tvBookName.setText(
                                "No books available"
                        );

                        tvBookAvailability.setText(
                                "Available: 0 / 0"
                        );

                        return;
                    }

                    QueryDocumentSnapshot document =
                            (QueryDocumentSnapshot) queryDocumentSnapshots
                                    .getDocuments()
                                    .get(0);

                    String title =
                            document.getString("title");

                    Long quantity =
                            document.getLong("quantity");

                    Long available =
                            document.getLong(
                                    "availableQuantity"
                            );

                    if (title == null) {
                        title = "Unknown Book";
                    }

                    if (quantity == null) {
                        quantity = 0L;
                    }

                    if (available == null) {
                        available = 0L;
                    }

                    tvBookName.setText(title);

                    tvBookAvailability.setText(
                            "Available: "
                                    + available
                                    + " / "
                                    + quantity
                    );
                })
                .addOnFailureListener(e -> {

                    tvBookName.setText(
                            "Unable to load book"
                    );

                    tvBookAvailability.setText(
                            "Available: --"
                    );
                });
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (db != null) {

            loadTotalBooks();
            loadTotalMembers();
            loadBorrowedCount();
            loadLatestBook();
        }
    }
}
package com.example.librarymanagementsystem;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ReturnBookActivity extends AppCompatActivity {

    private Spinner spinnerIssuedBook;
    private EditText etReturnDate;

    private Button btnReturnBook;
    private Button btnCancelReturn;

    private FirebaseFirestore db;

    private ArrayList<Borrower> borrowerList;
    private ArrayList<String> borrowerNames;

    private ArrayAdapter<String> borrowerAdapter;

    private String selectedReturnDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_return_book);

        // Connect XML
        spinnerIssuedBook = findViewById(R.id.spinnerIssuedBook);
        etReturnDate = findViewById(R.id.etReturnDate);

        btnReturnBook = findViewById(R.id.btnReturnBook);
        btnCancelReturn = findViewById(R.id.btnCancelReturn);

        // Firebase
        db = FirebaseFirestore.getInstance();

        // Lists
        borrowerList = new ArrayList<>();
        borrowerNames = new ArrayList<>();

        // Spinner adapter
        borrowerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                borrowerNames
        );

        borrowerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerIssuedBook.setAdapter(borrowerAdapter);

        // Load issued books
        loadIssuedBooks();

        // Return date
        etReturnDate.setOnClickListener(v ->
                showReturnDatePicker()
        );

        // Return book
        btnReturnBook.setOnClickListener(v ->
                returnBook()
        );

        // Cancel
        btnCancelReturn.setOnClickListener(v ->
                finish()
        );
    }

    private void loadIssuedBooks() {

        db.collection("issued_books")
                .whereEqualTo("status", "Issued")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    borrowerList.clear();
                    borrowerNames.clear();

                    for (DocumentSnapshot document :
                            queryDocumentSnapshots) {

                        Borrower borrower =
                                document.toObject(Borrower.class);

                        if (borrower != null) {

                            borrower.setId(
                                    document.getId()
                            );

                            borrowerList.add(borrower);

                            borrowerNames.add(
                                    borrower.getStudentName()
                                            + " - "
                                            + borrower.getBookTitle()
                                            + " - Due: "
                                            + borrower.getDueDate()
                            );
                        }
                    }

                    borrowerAdapter.notifyDataSetChanged();

                    if (borrowerList.isEmpty()) {

                        Toast.makeText(
                                ReturnBookActivity.this,
                                "No issued books found",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            ReturnBookActivity.this,
                            "Error loading issued books: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void showReturnDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog =
                new DatePickerDialog(
                        this,
                        (view, year, month, dayOfMonth) -> {

                            Calendar selected =
                                    Calendar.getInstance();

                            selected.set(
                                    year,
                                    month,
                                    dayOfMonth
                            );

                            SimpleDateFormat format =
                                    new SimpleDateFormat(
                                            "dd/MM/yyyy",
                                            Locale.getDefault()
                                    );

                            selectedReturnDate =
                                    format.format(
                                            selected.getTime()
                                    );

                            etReturnDate.setText(
                                    selectedReturnDate
                            );
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                );

        datePickerDialog.show();
    }

    private void returnBook() {

        if (borrowerList.isEmpty()) {

            Toast.makeText(
                    this,
                    "No issued books available",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (selectedReturnDate.isEmpty()) {

            Toast.makeText(
                    this,
                    "Select return date",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int selectedPosition =
                spinnerIssuedBook.getSelectedItemPosition();

        Borrower selectedBorrower =
                borrowerList.get(selectedPosition);

        // Update issued book status
        Map<String, Object> updates = new HashMap<>();

        updates.put("status", "Returned");
        updates.put("returnDate", selectedReturnDate);

        db.collection("issued_books")
                .document(selectedBorrower.getId())
                .update(updates)
                .addOnSuccessListener(unused -> {

                    // Increase available quantity
                    increaseBookQuantity(
                            selectedBorrower
                    );
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            ReturnBookActivity.this,
                            "Error returning book: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void increaseBookQuantity(Borrower borrower) {

        db.collection("books")
                .document(borrower.getBookId())
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {

                        Toast.makeText(
                                ReturnBookActivity.this,
                                "Book record not found",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    Long available =
                            documentSnapshot.getLong(
                                    "availableQuantity"
                            );

                    Long quantity =
                            documentSnapshot.getLong(
                                    "quantity"
                            );

                    if (available == null) {
                        available = 0L;
                    }

                    if (quantity == null) {
                        quantity = available + 1;
                    }

                    long newAvailable =
                            Math.min(
                                    available + 1,
                                    quantity
                            );

                    db.collection("books")
                            .document(borrower.getBookId())
                            .update(
                                    "availableQuantity",
                                    newAvailable
                            )
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(
                                        ReturnBookActivity.this,
                                        "Book returned successfully",
                                        Toast.LENGTH_LONG
                                ).show();

                                finish();
                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(
                                        ReturnBookActivity.this,
                                        "Return saved, but book quantity update failed: "
                                                + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            ReturnBookActivity.this,
                            "Error finding book: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
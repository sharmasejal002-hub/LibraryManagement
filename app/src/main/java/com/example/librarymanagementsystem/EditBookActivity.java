package com.example.librarymanagementsystem;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditBookActivity extends AppCompatActivity {

    private EditText etEditBookTitle;
    private EditText etEditAuthor;
    private EditText etEditCategory;
    private EditText etEditISBN;
    private EditText etEditQuantity;

    private Button btnUpdateBook;
    private Button btnCancelEditBook;

    private FirebaseFirestore db;

    private String bookId;

    private long oldQuantity;
    private long oldAvailableQuantity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_book);

        // Connect XML
        etEditBookTitle = findViewById(R.id.etEditBookTitle);
        etEditAuthor = findViewById(R.id.etEditAuthor);
        etEditCategory = findViewById(R.id.etEditCategory);
        etEditISBN = findViewById(R.id.etEditISBN);
        etEditQuantity = findViewById(R.id.etEditQuantity);

        btnUpdateBook = findViewById(R.id.btnUpdateBook);
        btnCancelEditBook = findViewById(R.id.btnCancelEditBook);

        // Firebase
        db = FirebaseFirestore.getInstance();

        // Get selected book ID
        bookId = getIntent().getStringExtra("bookId");

        if (bookId == null || bookId.isEmpty()) {

            Toast.makeText(
                    this,
                    "Book not found",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        // Load book
        loadBook();

        // Update
        btnUpdateBook.setOnClickListener(v ->
                updateBook()
        );

        // Cancel
        btnCancelEditBook.setOnClickListener(v ->
                finish()
        );
    }

    private void loadBook() {

        db.collection("books")
                .document(bookId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {

                        Toast.makeText(
                                this,
                                "Book not found",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                    }

                    String title =
                            documentSnapshot.getString("title");

                    String author =
                            documentSnapshot.getString("author");

                    String category =
                            documentSnapshot.getString("category");

                    String isbn =
                            documentSnapshot.getString("isbn");

                    Long quantity =
                            documentSnapshot.getLong("quantity");

                    Long availableQuantity =
                            documentSnapshot.getLong(
                                    "availableQuantity"
                            );

                    if (quantity == null) {
                        quantity = 0L;
                    }

                    if (availableQuantity == null) {
                        availableQuantity = 0L;
                    }

                    oldQuantity = quantity;
                    oldAvailableQuantity = availableQuantity;

                    etEditBookTitle.setText(
                            title != null ? title : ""
                    );

                    etEditAuthor.setText(
                            author != null ? author : ""
                    );

                    etEditCategory.setText(
                            category != null ? category : ""
                    );

                    etEditISBN.setText(
                            isbn != null ? isbn : ""
                    );

                    etEditQuantity.setText(
                            String.valueOf(quantity)
                    );
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Error loading book: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void updateBook() {

        String title =
                etEditBookTitle.getText()
                        .toString()
                        .trim();

        String author =
                etEditAuthor.getText()
                        .toString()
                        .trim();

        String category =
                etEditCategory.getText()
                        .toString()
                        .trim();

        String isbn =
                etEditISBN.getText()
                        .toString()
                        .trim();

        String quantityText =
                etEditQuantity.getText()
                        .toString()
                        .trim();

        // Validation
        if (TextUtils.isEmpty(title)) {

            etEditBookTitle.setError(
                    "Enter book title"
            );

            etEditBookTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(author)) {

            etEditAuthor.setError(
                    "Enter author"
            );

            etEditAuthor.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(category)) {

            etEditCategory.setError(
                    "Enter category"
            );

            etEditCategory.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(isbn)) {

            etEditISBN.setError(
                    "Enter ISBN"
            );

            etEditISBN.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(quantityText)) {

            etEditQuantity.setError(
                    "Enter quantity"
            );

            etEditQuantity.requestFocus();
            return;
        }

        long newQuantity;

        try {

            newQuantity =
                    Long.parseLong(quantityText);

        } catch (NumberFormatException e) {

            etEditQuantity.setError(
                    "Enter a valid number"
            );

            etEditQuantity.requestFocus();
            return;
        }

        if (newQuantity <= 0) {

            etEditQuantity.setError(
                    "Quantity must be greater than 0"
            );

            etEditQuantity.requestFocus();
            return;
        }

        /*
         * Calculate how many copies are currently issued.
         *
         * Example:
         * Total = 5
         * Available = 4
         *
         * Therefore:
         * Issued = 1
         */
        long issuedCopies =
                oldQuantity - oldAvailableQuantity;

        if (newQuantity < issuedCopies) {

            etEditQuantity.setError(
                    "Quantity cannot be less than "
                            + issuedCopies
                            + " issued copies"
            );

            etEditQuantity.requestFocus();
            return;
        }

        /*
         * Preserve the number of issued copies.
         *
         * Example:
         * Old: 5 total, 4 available
         * New total: 10
         *
         * New available = 10 - 1 = 9
         */
        long newAvailableQuantity =
                newQuantity - issuedCopies;

        // Create update map
        Map<String, Object> updates =
                new HashMap<>();

        updates.put("title", title);
        updates.put("author", author);
        updates.put("category", category);
        updates.put("isbn", isbn);
        updates.put("quantity", newQuantity);
        updates.put(
                "availableQuantity",
                newAvailableQuantity
        );

        // Update Firebase
        db.collection("books")
                .document(bookId)
                .update(updates)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Book updated successfully",
                            Toast.LENGTH_LONG
                    ).show();

                    finish();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Error updating book: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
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

public class AddBookActivity extends AppCompatActivity {

    private EditText etBookTitle;
    private EditText etAuthor;
    private EditText etCategory;
    private EditText etISBN;
    private EditText etQuantity;

    private Button btnSaveBook;
    private Button btnCancel;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_book);

        // Connect XML fields
        etBookTitle = findViewById(R.id.etBookTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etCategory = findViewById(R.id.etCategory);
        etISBN = findViewById(R.id.etISBN);
        etQuantity = findViewById(R.id.etQuantity);

        btnSaveBook = findViewById(R.id.btnSaveBook);
        btnCancel = findViewById(R.id.btnCancel);

        // Connect Firestore
        db = FirebaseFirestore.getInstance();

        // Save button
        btnSaveBook.setOnClickListener(v -> {

            Toast.makeText(
                    AddBookActivity.this,
                    "Save button clicked",
                    Toast.LENGTH_SHORT
            ).show();

            saveBook();
        });

        // Cancel button
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveBook() {

        Toast.makeText(
                AddBookActivity.this,
                "saveBook() started",
                Toast.LENGTH_SHORT
        ).show();

        String title = etBookTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String isbn = etISBN.getText().toString().trim();
        String quantityText = etQuantity.getText().toString().trim();


        Toast.makeText(
                AddBookActivity.this,
                "Title: " + title + "\nQuantity: " + quantityText,
                Toast.LENGTH_LONG
        ).show();

        // Validate book title
        if (TextUtils.isEmpty(title)) {
            etBookTitle.setError("Enter book title");
            etBookTitle.requestFocus();
            return;
        }

        // Validate author
        if (TextUtils.isEmpty(author)) {
            etAuthor.setError("Enter author");
            etAuthor.requestFocus();
            return;
        }

        // Validate category
        if (TextUtils.isEmpty(category)) {
            etCategory.setError("Enter category");
            etCategory.requestFocus();
            return;
        }

        // Validate ISBN
        if (TextUtils.isEmpty(isbn)) {
            etISBN.setError("Enter ISBN");
            etISBN.requestFocus();
            return;
        }

        // Validate quantity
        if (TextUtils.isEmpty(quantityText)) {
            etQuantity.setError("Enter quantity");
            etQuantity.requestFocus();
            return;
        }

        int quantity;

        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException e) {
            etQuantity.setError("Enter a valid number");
            etQuantity.requestFocus();
            return;
        }

        if (quantity <= 0) {
            etQuantity.setError("Quantity must be greater than 0");
            etQuantity.requestFocus();
            return;
        }

        // Create book object
        Map<String, Object> book = new HashMap<>();

        book.put("title", title);
        book.put("author", author);
        book.put("category", category);
        book.put("isbn", isbn);
        book.put("quantity", quantity);
        book.put("availableQuantity", quantity);

        // Save to Firestore
// Save to Firestore
        Toast.makeText(
                AddBookActivity.this,
                "Trying to save to Firebase...",
                Toast.LENGTH_SHORT
        ).show();

        db.collection("books")
                .add(book)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(
                            AddBookActivity.this,
                            "BOOK SAVED SUCCESSFULLY",
                            Toast.LENGTH_LONG
                    ).show();

                    etBookTitle.setText("");
                    etAuthor.setText("");
                    etCategory.setText("");
                    etISBN.setText("");
                    etQuantity.setText("");

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            AddBookActivity.this,
                            "FIREBASE ERROR:\n" + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
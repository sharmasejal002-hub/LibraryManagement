package com.example.librarymanagementsystem;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class BooksActivity extends AppCompatActivity {

    private RecyclerView recyclerBooks;
    private EditText etSearchBook;

    private BookAdapter bookAdapter;

    private ArrayList<Book> bookList;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_books);

        // Connect XML
        recyclerBooks = findViewById(R.id.recyclerBooks);
        etSearchBook = findViewById(R.id.etSearchBook);

        // Firebase
        db = FirebaseFirestore.getInstance();

        // Book list
        bookList = new ArrayList<>();

        // RecyclerView
        recyclerBooks.setLayoutManager(
                new LinearLayoutManager(this)
        );

        bookAdapter = new BookAdapter(bookList);

        recyclerBooks.setAdapter(bookAdapter);

        // Load books from Firebase
        loadBooks();

        // Search
        etSearchBook.addTextChangedListener(new TextWatcher() {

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

                bookAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadBooks() {

        db.collection("books")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    bookList.clear();

                    for (QueryDocumentSnapshot document :
                            queryDocumentSnapshots) {

                        Book book = document.toObject(Book.class);

                        book.setId(document.getId());

                        bookList.add(book);
                    }

                    bookAdapter.updateList(bookList);

                    if (bookList.isEmpty()) {

                        Toast.makeText(
                                BooksActivity.this,
                                "No books found",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            BooksActivity.this,
                            "Error loading books: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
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
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class IssueBookActivity extends AppCompatActivity {

    private Spinner spinnerStudent;
    private Spinner spinnerBook;

    private EditText etIssueDate;
    private EditText etDueDate;

    private Button btnIssueBook;
    private Button btnCancelIssue;

    private FirebaseFirestore db;

    private ArrayList<Member> memberList;
    private ArrayList<Book> bookList;

    private ArrayList<String> studentNames;
    private ArrayList<String> bookNames;

    private ArrayAdapter<String> studentAdapter;
    private ArrayAdapter<String> bookAdapter;

    private String selectedIssueDate = "";
    private String selectedDueDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_issue_book);

        // Connect XML
        spinnerStudent = findViewById(R.id.spinnerStudent);
        spinnerBook = findViewById(R.id.spinnerBook);

        etIssueDate = findViewById(R.id.etIssueDate);
        etDueDate = findViewById(R.id.etDueDate);

        btnIssueBook = findViewById(R.id.btnIssueBook);
        btnCancelIssue = findViewById(R.id.btnCancelIssue);

        // Firebase
        db = FirebaseFirestore.getInstance();

        // Lists
        memberList = new ArrayList<>();
        bookList = new ArrayList<>();

        studentNames = new ArrayList<>();
        bookNames = new ArrayList<>();

        // Student adapter
        studentAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                studentNames
        );

        studentAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerStudent.setAdapter(studentAdapter);

        // Book adapter
        bookAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                bookNames
        );

        bookAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerBook.setAdapter(bookAdapter);

        // Load data
        loadMembers();
        loadBooks();

        // Date pickers
        etIssueDate.setOnClickListener(v ->
                showDatePicker(true)
        );

        etDueDate.setOnClickListener(v ->
                showDatePicker(false)
        );

        // Issue book
        btnIssueBook.setOnClickListener(v ->
                issueBook()
        );

        // Cancel
        btnCancelIssue.setOnClickListener(v ->
                finish()
        );
    }

    private void loadMembers() {

        db.collection("members")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    memberList.clear();
                    studentNames.clear();

                    for (DocumentSnapshot document :
                            queryDocumentSnapshots) {

                        Member member =
                                document.toObject(Member.class);

                        if (member != null) {

                            member.setId(document.getId());

                            memberList.add(member);

                            studentNames.add(
                                    member.getName()
                                            + " - "
                                            + member.getStudentId()
                            );
                        }
                    }

                    studentAdapter.notifyDataSetChanged();

                    if (memberList.isEmpty()) {

                        Toast.makeText(
                                IssueBookActivity.this,
                                "No students found",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            IssueBookActivity.this,
                            "Error loading students: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void loadBooks() {

        db.collection("books")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    bookList.clear();
                    bookNames.clear();

                    for (DocumentSnapshot document :
                            queryDocumentSnapshots) {

                        Book book =
                                document.toObject(Book.class);

                        if (book != null) {

                            book.setId(document.getId());

                            bookList.add(book);

                            bookNames.add(
                                    book.getTitle()
                                            + " - Available: "
                                            + book.getAvailableQuantity()
                            );
                        }
                    }

                    bookAdapter.notifyDataSetChanged();

                    if (bookList.isEmpty()) {

                        Toast.makeText(
                                IssueBookActivity.this,
                                "No books found",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            IssueBookActivity.this,
                            "Error loading books: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void showDatePicker(boolean isIssueDate) {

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

                            String date =
                                    format.format(
                                            selected.getTime()
                                    );

                            if (isIssueDate) {

                                selectedIssueDate = date;
                                etIssueDate.setText(date);

                            } else {

                                selectedDueDate = date;
                                etDueDate.setText(date);
                            }
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                );

        datePickerDialog.show();
    }

    private void issueBook() {

        if (memberList.isEmpty()) {

            Toast.makeText(
                    this,
                    "No students available",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (bookList.isEmpty()) {

            Toast.makeText(
                    this,
                    "No books available",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (selectedIssueDate.isEmpty()) {

            Toast.makeText(
                    this,
                    "Select issue date",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (selectedDueDate.isEmpty()) {

            Toast.makeText(
                    this,
                    "Select due date",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Member selectedMember =
                memberList.get(
                        spinnerStudent.getSelectedItemPosition()
                );

        Book selectedBook =
                bookList.get(
                        spinnerBook.getSelectedItemPosition()
                );

        if (selectedBook.getAvailableQuantity() <= 0) {

            Toast.makeText(
                    this,
                    "This book is not available",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // Create issue record
        Map<String, Object> issue = new HashMap<>();

        issue.put("studentId",
                selectedMember.getStudentId());

        issue.put("studentName",
                selectedMember.getName());

        issue.put("bookId",
                selectedBook.getId());

        issue.put("bookTitle",
                selectedBook.getTitle());

        issue.put("issueDate",
                selectedIssueDate);

        issue.put("dueDate",
                selectedDueDate);

        issue.put("status",
                "Issued");

        // Save issue record
        db.collection("issued_books")
                .add(issue)
                .addOnSuccessListener(documentReference -> {

                    // Reduce available quantity
                    long newAvailable =
                            selectedBook.getAvailableQuantity() - 1;

                    db.collection("books")
                            .document(selectedBook.getId())
                            .update(
                                    "availableQuantity",
                                    newAvailable
                            )
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(
                                        IssueBookActivity.this,
                                        "Book issued successfully",
                                        Toast.LENGTH_LONG
                                ).show();

                                finish();
                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(
                                        IssueBookActivity.this,
                                        "Book issued, but quantity update failed: "
                                                + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            IssueBookActivity.this,
                            "Error issuing book: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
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

public class EditMemberActivity extends AppCompatActivity {

    private EditText etEditMemberName;
    private EditText etEditStudentId;
    private EditText etEditCourse;
    private EditText etEditEmail;
    private EditText etEditPhone;

    private Button btnUpdateMember;
    private Button btnCancelEditMember;

    private FirebaseFirestore db;

    private String memberId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_member);

        // Connect XML
        etEditMemberName = findViewById(R.id.etEditMemberName);
        etEditStudentId = findViewById(R.id.etEditStudentId);
        etEditCourse = findViewById(R.id.etEditCourse);
        etEditEmail = findViewById(R.id.etEditEmail);
        etEditPhone = findViewById(R.id.etEditPhone);

        btnUpdateMember = findViewById(R.id.btnUpdateMember);
        btnCancelEditMember = findViewById(R.id.btnCancelEditMember);

        // Firebase
        db = FirebaseFirestore.getInstance();

        // Get member ID
        memberId = getIntent().getStringExtra("memberId");

        if (memberId == null || memberId.isEmpty()) {

            Toast.makeText(
                    this,
                    "Member not found",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        // Load member
        loadMember();

        // Update member
        btnUpdateMember.setOnClickListener(v ->
                updateMember()
        );

        // Cancel
        btnCancelEditMember.setOnClickListener(v ->
                finish()
        );
    }

    private void loadMember() {

        db.collection("members")
                .document(memberId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {

                        Toast.makeText(
                                this,
                                "Member not found",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                    }

                    String name =
                            documentSnapshot.getString("name");

                    String studentId =
                            documentSnapshot.getString("studentId");

                    String course =
                            documentSnapshot.getString("course");

                    String email =
                            documentSnapshot.getString("email");

                    String phone =
                            documentSnapshot.getString("phone");

                    etEditMemberName.setText(
                            name != null ? name : ""
                    );

                    etEditStudentId.setText(
                            studentId != null ? studentId : ""
                    );

                    etEditCourse.setText(
                            course != null ? course : ""
                    );

                    etEditEmail.setText(
                            email != null ? email : ""
                    );

                    etEditPhone.setText(
                            phone != null ? phone : ""
                    );
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Error loading member: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void updateMember() {

        String name =
                etEditMemberName.getText()
                        .toString()
                        .trim();

        String studentId =
                etEditStudentId.getText()
                        .toString()
                        .trim();

        String course =
                etEditCourse.getText()
                        .toString()
                        .trim();

        String email =
                etEditEmail.getText()
                        .toString()
                        .trim();

        String phone =
                etEditPhone.getText()
                        .toString()
                        .trim();

        // Validation
        if (TextUtils.isEmpty(name)) {

            etEditMemberName.setError(
                    "Enter member name"
            );

            etEditMemberName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(studentId)) {

            etEditStudentId.setError(
                    "Enter student ID"
            );

            etEditStudentId.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(course)) {

            etEditCourse.setError(
                    "Enter course"
            );

            etEditCourse.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {

            etEditEmail.setError(
                    "Enter email"
            );

            etEditEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(phone)) {

            etEditPhone.setError(
                    "Enter phone number"
            );

            etEditPhone.requestFocus();
            return;
        }

        // Create update map
        Map<String, Object> updates =
                new HashMap<>();

        updates.put("name", name);
        updates.put("studentId", studentId);
        updates.put("course", course);
        updates.put("email", email);
        updates.put("phone", phone);

        // Update Firebase
        db.collection("members")
                .document(memberId)
                .update(updates)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Member updated successfully",
                            Toast.LENGTH_LONG
                    ).show();

                    finish();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Error updating member: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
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

public class MemberActivity extends AppCompatActivity {

    private EditText etMemberName;
    private EditText etStudentId;
    private EditText etCourse;
    private EditText etEmail;
    private EditText etPhone;

    private Button btnSaveMember;
    private Button btnCancelMember;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member);

        // Connect XML fields
        etMemberName = findViewById(R.id.etMemberName);
        etStudentId = findViewById(R.id.etStudentId);
        etCourse = findViewById(R.id.etCourse);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);

        btnSaveMember = findViewById(R.id.btnSaveMember);
        btnCancelMember = findViewById(R.id.btnCancelMember);

        // Connect Firebase
        db = FirebaseFirestore.getInstance();

        // Save member
        btnSaveMember.setOnClickListener(v -> saveMember());

        // Cancel
        btnCancelMember.setOnClickListener(v -> finish());
    }

    private void saveMember() {

        String name = etMemberName.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();
        String course = etCourse.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        // Validate name
        if (TextUtils.isEmpty(name)) {
            etMemberName.setError("Enter student name");
            etMemberName.requestFocus();
            return;
        }

        // Validate student ID
        if (TextUtils.isEmpty(studentId)) {
            etStudentId.setError("Enter student ID");
            etStudentId.requestFocus();
            return;
        }

        // Validate course
        if (TextUtils.isEmpty(course)) {
            etCourse.setError("Enter course");
            etCourse.requestFocus();
            return;
        }

        // Validate email
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Enter email");
            etEmail.requestFocus();
            return;
        }

        // Validate phone
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Enter phone number");
            etPhone.requestFocus();
            return;
        }

        // Create member data
        Map<String, Object> member = new HashMap<>();

        member.put("name", name);
        member.put("studentId", studentId);
        member.put("course", course);
        member.put("email", email);
        member.put("phone", phone);

        // Save to Firestore
        db.collection("members")
                .add(member)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(
                            MemberActivity.this,
                            "Member added successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                    // Clear form
                    etMemberName.setText("");
                    etStudentId.setText("");
                    etCourse.setText("");
                    etEmail.setText("");
                    etPhone.setText("");
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            MemberActivity.this,
                            "Firebase Error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
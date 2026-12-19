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

public class MembersActivity extends AppCompatActivity {

    private RecyclerView recyclerMembers;
    private EditText etSearchMember;

    private MemberAdapter memberAdapter;
    private ArrayList<Member> memberList;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_members);

        // Connect XML
        recyclerMembers = findViewById(R.id.recyclerMembers);
        etSearchMember = findViewById(R.id.etSearchMember);

        // Connect Firebase
        db = FirebaseFirestore.getInstance();

        // Create member list
        memberList = new ArrayList<>();

        // RecyclerView
        recyclerMembers.setLayoutManager(
                new LinearLayoutManager(this)
        );

        memberAdapter = new MemberAdapter(memberList);

        recyclerMembers.setAdapter(memberAdapter);

        // Load members from Firebase
        loadMembers();

        // Search members
        etSearchMember.addTextChangedListener(new TextWatcher() {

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

                memberAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadMembers() {

        db.collection("members")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    memberList.clear();

                    for (QueryDocumentSnapshot document :
                            queryDocumentSnapshots) {

                        Member member =
                                document.toObject(Member.class);

                        member.setId(document.getId());

                        memberList.add(member);
                    }

                    memberAdapter.updateList(memberList);

                    if (memberList.isEmpty()) {

                        Toast.makeText(
                                MembersActivity.this,
                                "No members found",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            MembersActivity.this,
                            "Error loading members: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
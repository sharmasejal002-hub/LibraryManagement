package com.example.librarymanagementsystem;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class MemberAdapter
        extends RecyclerView.Adapter<MemberAdapter.MemberViewHolder> {

    private List<Member> memberList;
    private List<Member> originalList;

    public MemberAdapter(List<Member> memberList) {
        this.memberList = memberList;
        this.originalList = new ArrayList<>(memberList);
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_member, parent, false);

        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MemberViewHolder holder,
            int position) {

        Member member = memberList.get(position);

        // Display member information
        holder.tvName.setText(member.getName());

        holder.tvStudentId.setText(
                "Student ID: " + member.getStudentId()
        );

        holder.tvCourse.setText(
                "Course: " + member.getCourse()
        );

        holder.tvEmail.setText(
                "Email: " + member.getEmail()
        );

        holder.tvPhone.setText(
                "Phone: " + member.getPhone()
        );

        // EDIT MEMBER
        holder.btnEditMember.setOnClickListener(v -> {

            Intent intent = new Intent(
                    v.getContext(),
                    EditMemberActivity.class
            );

            intent.putExtra(
                    "memberId",
                    member.getId()
            );

            v.getContext().startActivity(intent);
        });

        // DELETE MEMBER
        holder.btnDeleteMember.setOnClickListener(v -> {

            showDeleteConfirmation(
                    v.getContext(),
                    member
            );
        });
    }

    // Show confirmation dialog
    private void showDeleteConfirmation(
            Context context,
            Member member) {

        AlertDialog dialog =
                new AlertDialog.Builder(context)
                        .setTitle("Delete Member")
                        .setMessage(
                                "Are you sure you want to delete \""
                                        + member.getName()
                                        + "\"?"
                        )
                        .setPositiveButton(
                                "DELETE",
                                null
                        )
                        .setNegativeButton(
                                "CANCEL",
                                null
                        )
                        .create();

        dialog.setOnShowListener(dialogInterface -> {

            Button deleteButton =
                    dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE
                    );

            deleteButton.setOnClickListener(v -> {

                deleteMember(
                        context,
                        member,
                        dialog
                );
            });
        });

        dialog.show();
    }

    // Delete member
    private void deleteMember(
            Context context,
            Member member,
            AlertDialog dialog) {

        FirebaseFirestore db =
                FirebaseFirestore.getInstance();

        // First check if the member currently
        // has an issued book.
        db.collection("issued_books")
                .whereEqualTo(
                        "studentId",
                        member.getStudentId()
                )
                .whereEqualTo(
                        "status",
                        "Issued"
                )
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    // Member has an active issued book
                    if (!querySnapshot.isEmpty()) {

                        Toast.makeText(
                                context,
                                "Cannot delete member. "
                                        + "This member currently has "
                                        + "an issued book.",
                                Toast.LENGTH_LONG
                        ).show();

                        dialog.dismiss();
                        return;
                    }

                    // No active issued books.
                    // Delete member from Firebase.
                    db.collection("members")
                            .document(member.getId())
                            .delete()
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(
                                        context,
                                        "Member deleted successfully",
                                        Toast.LENGTH_SHORT
                                ).show();

                                // Remove from lists
                                memberList.remove(member);
                                originalList.remove(member);

                                notifyDataSetChanged();

                                dialog.dismiss();
                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(
                                        context,
                                        "Error deleting member: "
                                                + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            context,
                            "Could not check issued books: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    @Override
    public int getItemCount() {
        return memberList.size();
    }

    // Search members
    public void filter(String text) {

        memberList.clear();

        if (text == null || text.trim().isEmpty()) {

            memberList.addAll(originalList);

        } else {

            String searchText =
                    text.toLowerCase().trim();

            for (Member member : originalList) {

                if (member.getName()
                        .toLowerCase()
                        .contains(searchText)

                        || member.getStudentId()
                        .toLowerCase()
                        .contains(searchText)

                        || member.getCourse()
                        .toLowerCase()
                        .contains(searchText)

                        || member.getEmail()
                        .toLowerCase()
                        .contains(searchText)

                        || member.getPhone()
                        .toLowerCase()
                        .contains(searchText)) {

                    memberList.add(member);
                }
            }
        }

        notifyDataSetChanged();
    }

    // Update adapter list
    public void updateList(List<Member> newList) {

        List<Member> copy =
                new ArrayList<>(newList);

        memberList.clear();
        memberList.addAll(copy);

        originalList.clear();
        originalList.addAll(copy);

        notifyDataSetChanged();
    }

    // ViewHolder
    static class MemberViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvName;
        TextView tvStudentId;
        TextView tvCourse;
        TextView tvEmail;
        TextView tvPhone;

        Button btnEditMember;
        Button btnDeleteMember;

        public MemberViewHolder(
                @NonNull View itemView) {

            super(itemView);

            tvName = itemView.findViewById(
                    R.id.tvMemberName
            );

            tvStudentId = itemView.findViewById(
                    R.id.tvStudentId
            );

            tvCourse = itemView.findViewById(
                    R.id.tvMemberCourse
            );

            tvEmail = itemView.findViewById(
                    R.id.tvMemberEmail
            );

            tvPhone = itemView.findViewById(
                    R.id.tvMemberPhone
            );

            btnEditMember = itemView.findViewById(
                    R.id.btnEditMember
            );

            btnDeleteMember = itemView.findViewById(
                    R.id.btnDeleteMember
            );
        }
    }
}
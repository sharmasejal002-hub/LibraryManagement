package com.example.librarymanagementsystem;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BorrowerAdapter
        extends RecyclerView.Adapter<BorrowerAdapter.BorrowerViewHolder> {

    private List<Borrower> borrowerList;
    private List<Borrower> originalList;

    public BorrowerAdapter(List<Borrower> borrowerList) {
        this.borrowerList = borrowerList;
        this.originalList = new ArrayList<>(borrowerList);
    }

    @NonNull
    @Override
    public BorrowerViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_borrower, parent, false);

        return new BorrowerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull BorrowerViewHolder holder,
            int position) {

        Borrower borrower = borrowerList.get(position);

        holder.tvName.setText(
                borrower.getStudentName()
        );

        holder.tvStudentId.setText(
                "Student ID: "
                        + borrower.getStudentId()
        );

        holder.tvBook.setText(
                "📖 "
                        + borrower.getBookTitle()
        );

        holder.tvIssueDate.setText(
                "Issued: "
                        + borrower.getIssueDate()
        );

        holder.tvDueDate.setText(
                "Due: "
                        + borrower.getDueDate()
        );

        holder.tvStatus.setText(
                "Status: "
                        + borrower.getStatus()
        );

        // RETURN BOOK
        holder.btnReturnBook.setOnClickListener(v -> {

            showReturnConfirmation(
                    v.getContext(),
                    borrower
            );
        });
    }

    private void showReturnConfirmation(
            Context context,
            Borrower borrower) {

        new AlertDialog.Builder(context)
                .setTitle("Return Book")
                .setMessage(
                        "Return \""
                                + borrower.getBookTitle()
                                + "\" from "
                                + borrower.getStudentName()
                                + "?"
                )
                .setNegativeButton(
                        "CANCEL",
                        null
                )
                .setPositiveButton(
                        "RETURN",
                        (dialog, which) -> {

                            returnBook(
                                    context,
                                    borrower
                            );
                        }
                )
                .show();
    }

    private void returnBook(
            Context context,
            Borrower borrower) {

        FirebaseFirestore db =
                FirebaseFirestore.getInstance();

        if (borrower.getId() == null
                || borrower.getId().isEmpty()) {

            Toast.makeText(
                    context,
                    "Invalid borrowing record",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        if (borrower.getBookId() == null
                || borrower.getBookId().isEmpty()) {

            Toast.makeText(
                    context,
                    "Invalid book ID",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        /*
         * We update two Firebase documents:
         *
         * 1. issued_books
         *    status = Returned
         *
         * 2. books
         *    availableQuantity + 1
         */

        db.collection("books")
                .document(borrower.getBookId())
                .get()
                .addOnSuccessListener(bookDocument -> {

                    if (!bookDocument.exists()) {

                        Toast.makeText(
                                context,
                                "Book not found",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    Long availableQuantity =
                            bookDocument.getLong(
                                    "availableQuantity"
                            );

                    Long quantity =
                            bookDocument.getLong(
                                    "quantity"
                            );

                    if (availableQuantity == null) {
                        availableQuantity = 0L;
                    }

                    if (quantity == null) {
                        quantity = 0L;
                    }

                    /*
                     * Don't allow available quantity
                     * to become greater than total quantity.
                     */
                    long newAvailableQuantity =
                            availableQuantity + 1;

                    if (newAvailableQuantity > quantity) {

                        newAvailableQuantity = quantity;
                    }

                    // Create batch
                    WriteBatch batch =
                            db.batch();

                    // Update issued_books
                    Map<String, Object> issuedUpdate =
                            new HashMap<>();

                    issuedUpdate.put(
                            "status",
                            "Returned"
                    );

                    issuedUpdate.put(
                            "returnDate",
                            new java.text.SimpleDateFormat(
                                    "dd/MM/yyyy",
                                    java.util.Locale.getDefault()
                            ).format(
                                    new java.util.Date()
                            )
                    );

                    batch.update(
                            db.collection("issued_books")
                                    .document(borrower.getId()),
                            issuedUpdate
                    );

                    // Update books
                    Map<String, Object> bookUpdate =
                            new HashMap<>();

                    bookUpdate.put(
                            "availableQuantity",
                            newAvailableQuantity
                    );

                    batch.update(
                            db.collection("books")
                                    .document(
                                            borrower.getBookId()
                                    ),
                            bookUpdate
                    );

                    // Commit both updates
                    batch.commit()
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(
                                        context,
                                        "Book returned successfully",
                                        Toast.LENGTH_SHORT
                                ).show();

                                // Remove from active list
                                borrowerList.remove(
                                        borrower
                                );

                                originalList.remove(
                                        borrower
                                );

                                notifyDataSetChanged();
                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(
                                        context,
                                        "Error returning book: "
                                                + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            context,
                            "Error loading book: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    @Override
    public int getItemCount() {
        return borrowerList.size();
    }

    // SEARCH
    public void filter(String text) {

        borrowerList.clear();

        if (text == null
                || text.trim().isEmpty()) {

            borrowerList.addAll(
                    originalList
            );

        } else {

            String searchText =
                    text.toLowerCase().trim();

            for (Borrower borrower :
                    originalList) {

                if (borrower.getStudentName()
                        .toLowerCase()
                        .contains(searchText)

                        || borrower.getStudentId()
                        .toLowerCase()
                        .contains(searchText)

                        || borrower.getBookTitle()
                        .toLowerCase()
                        .contains(searchText)

                        || borrower.getStatus()
                        .toLowerCase()
                        .contains(searchText)) {

                    borrowerList.add(
                            borrower
                    );
                }
            }
        }

        notifyDataSetChanged();
    }

    // UPDATE LIST
    public void updateList(
            List<Borrower> newList) {

        List<Borrower> copy =
                new ArrayList<>(newList);

        borrowerList.clear();
        borrowerList.addAll(copy);

        originalList.clear();
        originalList.addAll(copy);

        notifyDataSetChanged();
    }

    // VIEW HOLDER
    static class BorrowerViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvName;
        TextView tvStudentId;
        TextView tvBook;
        TextView tvIssueDate;
        TextView tvDueDate;
        TextView tvStatus;

        Button btnReturnBook;

        public BorrowerViewHolder(
                @NonNull View itemView) {

            super(itemView);

            tvName = itemView.findViewById(
                    R.id.tvBorrowerName
            );

            tvStudentId = itemView.findViewById(
                    R.id.tvBorrowerStudentId
            );

            tvBook = itemView.findViewById(
                    R.id.tvBorrowedBook
            );

            tvIssueDate = itemView.findViewById(
                    R.id.tvIssueDate
            );

            tvDueDate = itemView.findViewById(
                    R.id.tvDueDate
            );

            tvStatus = itemView.findViewById(
                    R.id.tvBorrowerStatus
            );

            btnReturnBook = itemView.findViewById(
                    R.id.btnReturnBorrowerBook
            );
        }
    }
}
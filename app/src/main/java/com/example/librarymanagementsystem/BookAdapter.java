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

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private List<Book> bookList;
    private List<Book> originalList;

    public BookAdapter(List<Book> bookList) {
        this.bookList = bookList;
        this.originalList = new ArrayList<>(bookList);
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);

        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull BookViewHolder holder,
            int position) {

        Book book = bookList.get(position);

        holder.tvTitle.setText(book.getTitle());

        holder.tvAuthor.setText(
                "Author: " + book.getAuthor()
        );

        holder.tvCategory.setText(
                "Category: " + book.getCategory()
        );

        holder.tvISBN.setText(
                "ISBN: " + book.getIsbn()
        );

        holder.tvAvailable.setText(
                "Available: "
                        + book.getAvailableQuantity()
                        + " / "
                        + book.getQuantity()
        );

        // EDIT BOOK
        holder.btnEditBook.setOnClickListener(v -> {

            Intent intent = new Intent(
                    v.getContext(),
                    EditBookActivity.class
            );

            intent.putExtra(
                    "bookId",
                    book.getId()
            );

            v.getContext().startActivity(intent);
        });

        // DELETE BOOK
        holder.btnDeleteBook.setOnClickListener(v -> {

            showDeleteConfirmation(
                    v.getContext(),
                    book
            );
        });
    }

    private void showDeleteConfirmation(
            Context context,
            Book book) {

        AlertDialog dialog =
                new AlertDialog.Builder(context)
                        .setTitle("Delete Book")
                        .setMessage(
                                "Are you sure you want to delete \""
                                        + book.getTitle()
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

                deleteBook(
                        context,
                        book,
                        dialog
                );
            });
        });

        dialog.show();
    }

    private void deleteBook(
            Context context,
            Book book,
            AlertDialog dialog) {

        // Don't delete a book that is currently issued
        if (book.getAvailableQuantity()
                < book.getQuantity()) {

            Toast.makeText(
                    context,
                    "Cannot delete this book because it is currently issued.",
                    Toast.LENGTH_LONG
            ).show();

            dialog.dismiss();
            return;
        }

        FirebaseFirestore db =
                FirebaseFirestore.getInstance();

        db.collection("books")
                .document(book.getId())
                .delete()
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            context,
                            "Book deleted successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                    // Remove from both lists
                    bookList.remove(book);
                    originalList.remove(book);

                    notifyDataSetChanged();

                    dialog.dismiss();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            context,
                            "Error deleting book: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    public void filter(String text) {

        bookList.clear();

        if (text == null || text.trim().isEmpty()) {

            bookList.addAll(originalList);

        } else {

            String searchText =
                    text.toLowerCase().trim();

            for (Book book : originalList) {

                if (book.getTitle()
                        .toLowerCase()
                        .contains(searchText)

                        || book.getAuthor()
                        .toLowerCase()
                        .contains(searchText)

                        || book.getCategory()
                        .toLowerCase()
                        .contains(searchText)

                        || book.getIsbn()
                        .toLowerCase()
                        .contains(searchText)) {

                    bookList.add(book);
                }
            }
        }

        notifyDataSetChanged();
    }

    public void updateList(List<Book> newList) {

        List<Book> copy =
                new ArrayList<>(newList);

        bookList.clear();
        bookList.addAll(copy);

        originalList.clear();
        originalList.addAll(copy);

        notifyDataSetChanged();
    }

    static class BookViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvTitle;
        TextView tvAuthor;
        TextView tvCategory;
        TextView tvISBN;
        TextView tvAvailable;

        Button btnEditBook;
        Button btnDeleteBook;

        public BookViewHolder(
                @NonNull View itemView) {

            super(itemView);

            tvTitle = itemView.findViewById(
                    R.id.tvBookTitle
            );

            tvAuthor = itemView.findViewById(
                    R.id.tvBookAuthor
            );

            tvCategory = itemView.findViewById(
                    R.id.tvBookCategory
            );

            tvISBN = itemView.findViewById(
                    R.id.tvBookISBN
            );

            tvAvailable = itemView.findViewById(
                    R.id.tvBookAvailable
            );

            btnEditBook = itemView.findViewById(
                    R.id.btnEditBook
            );

            btnDeleteBook = itemView.findViewById(
                    R.id.btnDeleteBook
            );
        }
    }
}
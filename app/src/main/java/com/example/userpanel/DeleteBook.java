package com.example.userpanel;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;

public class DeleteBook extends AppCompatActivity {

    private MaterialButton selectBookBtn;
    private FirebaseAuth firebaseAuth;
    private DatabaseReference booksDatabase;

    private ArrayList<String> userBookTitles;
    private ArrayList<String> userBookIds;
    private HashMap<String, String> titleToKeyMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_book);

        bindViews();
        setupFirebase();
        fetchUserBooks();

        selectBookBtn.setOnClickListener(v -> displayBookSelectionDialog());
    }

    private void bindViews() {
        selectBookBtn = findViewById(R.id.btnDeleteBook);
    }

    private void setupFirebase() {
        firebaseAuth = FirebaseAuth.getInstance();
        booksDatabase = FirebaseDatabase.getInstance().getReference("UserBooks");
        userBookTitles = new ArrayList<>();
        userBookIds = new ArrayList<>();
        titleToKeyMap = new HashMap<>();
    }

    private void fetchUserBooks() {
        String uid = firebaseAuth.getCurrentUser().getUid();

        booksDatabase.orderByChild("userId").equalTo(uid)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        userBookTitles.clear();
                        userBookIds.clear();
                        titleToKeyMap.clear();

                        for (DataSnapshot bookSnap : snapshot.getChildren()) {
                            Book book = bookSnap.getValue(Book.class);
                            if (book != null) {
                                userBookTitles.add(book.getTitle());
                                userBookIds.add(bookSnap.getKey());
                                titleToKeyMap.put(book.getTitle(), bookSnap.getKey());
                            }
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(DeleteBook.this,
                                "Failed to load books: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void displayBookSelectionDialog() {
        if (userBookTitles.isEmpty()) {
            Toast.makeText(this, "No books found to delete", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] titlesArray = userBookTitles.toArray(new String[0]);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose a book to delete")
                .setItems(titlesArray, (dialog, which) -> {
                    String selectedTitle = titlesArray[which];
                    String bookKey = titleToKeyMap.get(selectedTitle);

                    confirmBookDeletion(selectedTitle, bookKey);
                })
                .show();
    }

    private void confirmBookDeletion(String title, String key) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Book")
                .setMessage("Do you really want to remove \"" + title + "\"?")
                .setPositiveButton("Yes", (d, w) -> {
                    booksDatabase.child(key).removeValue()
                            .addOnSuccessListener(aVoid ->
                                    Toast.makeText(this, "Book removed", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("No", null)
                .show();
    }
}

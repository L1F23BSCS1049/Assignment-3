package com.example.userpanel;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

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

public class updateBook extends AppCompatActivity {

    private Spinner spinnerBooks;
    private EditText etTitle, etAuthor, etISBN, etPublish;
    private MaterialButton btnUpdate;

    private FirebaseDatabase database;
    private DatabaseReference booksRef;
    private FirebaseAuth mAuth;

    private ArrayList<String> bookIds = new ArrayList<>();
    private ArrayList<String> bookTitles = new ArrayList<>();
    private HashMap<String, Book> bookMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_book);

        spinnerBooks = findViewById(R.id.spinnerBooks);
        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etISBN = findViewById(R.id.etISBN);
        etPublish = findViewById(R.id.etPublish);
        btnUpdate = findViewById(R.id.btnUpdate);

        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();
        booksRef = database.getReference("books");

        loadBooks();

        spinnerBooks.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                String selectedBookId = bookIds.get(position);
                Book book = bookMap.get(selectedBookId);
                if (book != null) {
                    etTitle.setText(book.getTitle());
                    etAuthor.setText(book.getAuthor());
                    etISBN.setText(book.getIsbn());
                    etPublish.setText(book.getPublishYear());
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        btnUpdate.setOnClickListener(v -> updateBook());
    }

    private void loadBooks() {
        String userId = mAuth.getCurrentUser().getUid();
        booksRef.orderByChild("userId").equalTo(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                bookIds.clear();
                bookTitles.clear();
                bookMap.clear();

                for (DataSnapshot bookSnapshot : snapshot.getChildren()) {
                    Book book = bookSnapshot.getValue(Book.class);
                    if (book != null) {
                        String id = bookSnapshot.getKey();
                        bookIds.add(id);
                        bookTitles.add(book.getTitle());
                        bookMap.put(id, book);
                    }
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(updateBook.this, android.R.layout.simple_spinner_item, bookTitles);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerBooks.setAdapter(adapter);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(updateBook.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateBook() {
        int position = spinnerBooks.getSelectedItemPosition();
        if (position < 0) return;

        String bookId = bookIds.get(position);
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String isbn = etISBN.getText().toString().trim();
        String publishYear = etPublish.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(author) || TextUtils.isEmpty(isbn) || TextUtils.isEmpty(publishYear)) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        Book updatedBook = new Book(title, author, isbn, publishYear, mAuth.getCurrentUser().getUid());
        booksRef.child(bookId).setValue(updatedBook)
                .addOnSuccessListener(aVoid -> Toast.makeText(updateBook.this, "Book updated successfully", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(updateBook.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}

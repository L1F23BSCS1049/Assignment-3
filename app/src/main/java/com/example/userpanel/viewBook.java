package com.example.userpanel;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class viewBook extends AppCompatActivity {

    private ListView listViewBooks;
    private ArrayList<String> bookList;
    private ArrayAdapter<String> adapter;

    private FirebaseAuth mAuth;
    private DatabaseReference booksRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_book);

        listViewBooks = findViewById(R.id.listViewBooks);
        bookList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, bookList);
        listViewBooks.setAdapter(adapter);

        mAuth = FirebaseAuth.getInstance();
        booksRef = FirebaseDatabase.getInstance().getReference("books");

        loadBooks();
    }

    private void loadBooks() {
        String userId = mAuth.getCurrentUser().getUid();

        booksRef.orderByChild("userId").equalTo(userId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        bookList.clear();
                        for (DataSnapshot bookSnapshot : snapshot.getChildren()) {
                            Book book = bookSnapshot.getValue(Book.class);
                            if (book != null) {
                                // Display book details as a single string
                                String bookInfo = "Title: " + book.getTitle() + "\n"
                                        + "Author: " + book.getAuthor() + "\n"
                                        + "ISBN: " + book.getIsbn() + "\n"
                                        + "Year: " + book.getPublishYear();
                                bookList.add(bookInfo);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(viewBook.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}

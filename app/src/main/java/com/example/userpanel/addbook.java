package com.example.userpanel;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class addbook extends AppCompatActivity {

    private EditText etBookTitle, etBookAuthor, etBookISBN, etPublishYear;
    private MaterialButton btnAddBook;

    private FirebaseAuth authInstance;
    private DatabaseReference bookNode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_addbook);

        initViews();
        setupFirebase();

        btnAddBook.setOnClickListener(v -> saveBook());
    }

    private void initViews() {
        etBookTitle = findViewById(R.id.etBookTitle);
        etBookAuthor = findViewById(R.id.etBookAuthor);
        etBookISBN = findViewById(R.id.etBookISBN);
        etPublishYear = findViewById(R.id.etPublishYear);
        btnAddBook = findViewById(R.id.btnAddBook);
    }

    private void setupFirebase() {
        authInstance = FirebaseAuth.getInstance();
        FirebaseDatabase db = FirebaseDatabase.getInstance();
        bookNode = db.getReference("UserBooks"); // same node as XML setup
    }

    private void saveBook() {
        String title = etBookTitle.getText().toString().trim();
        String author = etBookAuthor.getText().toString().trim();
        String isbn = etBookISBN.getText().toString().trim();
        String year = etPublishYear.getText().toString().trim();

        if (!validateFields(title, author, isbn, year)) return;

        String uid = authInstance.getCurrentUser().getUid();
        String key = bookNode.push().getKey();

        Book newBook = new Book(title, author, isbn, year, uid);

        if (key != null) {
            bookNode.child(key).setValue(newBook)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Book Added Successfully", Toast.LENGTH_SHORT).show();
                        clearInputs();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        }
    }

    private boolean validateFields(String title, String author, String isbn, String year) {

        if (TextUtils.isEmpty(title)) {
            etBookTitle.setError("Enter book title");
            return false;
        }

        if (TextUtils.isEmpty(author)) {
            etBookAuthor.setError("Enter author name");
            return false;
        }

        if (TextUtils.isEmpty(isbn)) {
            etBookISBN.setError("Enter ISBN");
            return false;
        }

        if (TextUtils.isEmpty(year)) {
            etPublishYear.setError("Enter publish year");
            return false;
        }

        return true;
    }

    private void clearInputs() {
        etBookTitle.setText("");
        etBookAuthor.setText("");
        etBookISBN.setText("");
        etPublishYear.setText("");
    }
}

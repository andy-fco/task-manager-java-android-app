package com.example.taskmanager.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.taskmanager.R;
import com.example.taskmanager.models.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class CreateTaskActivity extends AppCompatActivity {

    private EditText inputTitulo, inputDesc;
    private Spinner spinnerPrioridad;
    private Button btnGuardar;

    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_task);


        inputTitulo = findViewById(R.id.inputTitulo);
        inputDesc = findViewById(R.id.inputDesc);
        spinnerPrioridad = findViewById(R.id.spinnerPrioridad);
        btnGuardar = findViewById(R.id.btnGuardar);


        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();


        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String titulo = inputTitulo.getText().toString().trim();
                String descripcion = inputDesc.getText().toString().trim();
                String prioridad = spinnerPrioridad.getSelectedItem().toString();

                if (titulo.isEmpty()) {
                    Toast.makeText(CreateTaskActivity.this, "Falta el título", Toast.LENGTH_SHORT).show();
                    return;
                }

                guardarTarea(titulo, descripcion, prioridad);
            }
        });
    }

    private void guardarTarea(String titulo, String descripcion, String prioridad) {


        String id = db.collection("tasks").document().getId();

        Map<String, Object> data = new HashMap<>();
        data.put("id", id);
        data.put("title", titulo);
        data.put("description", descripcion);
        data.put("priority", prioridad);
        data.put("completed", false);
        data.put("userId", userId);
        data.put("createdAt", System.currentTimeMillis());

        db.collection("tasks").document(id)
                .set(data)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Tarea creada", Toast.LENGTH_SHORT).show();
                    finish(); // vuelve al MainActivity
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}

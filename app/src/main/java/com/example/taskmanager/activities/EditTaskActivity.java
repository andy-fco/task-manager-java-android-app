package com.example.taskmanager.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.taskmanager.R;
import com.example.taskmanager.models.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class EditTaskActivity extends AppCompatActivity {

    private EditText edtTitle, edtDescription;
    private Spinner spinnerPriority;
    private Button btnGuardar;

    private FirebaseFirestore db;
    private String taskId;
    private Task task;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_task);

        edtTitle = findViewById(R.id.edtTitle);
        edtDescription = findViewById(R.id.edtDesc);
        spinnerPriority = findViewById(R.id.spinnerPrioridad);
        btnGuardar = findViewById(R.id.btnGuardar);

        db = FirebaseFirestore.getInstance();
        taskId = getIntent().getStringExtra("taskId");


        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.prioridades, // supongo que ya tenés las opciones
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(adapter);

        if (taskId != null) {
            cargarTarea();
        } else {
            Toast.makeText(this, "ID de tarea no recibido", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnGuardar.setOnClickListener(v -> guardarCambios());
    }

    private void cargarTarea() {
        DocumentReference docRef = db.collection("tasks").document(taskId);
        docRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                task = documentSnapshot.toObject(Task.class);
                if (task != null) {
                    edtTitle.setText(task.getTitle());
                    edtDescription.setText(task.getDescription());


                    String prioridad = task.getPriority();
                    int spinnerPosition = ((ArrayAdapter) spinnerPriority.getAdapter()).getPosition(prioridad);
                    spinnerPriority.setSelection(spinnerPosition);
                }
            } else {
                Toast.makeText(this, "Tarea no encontrada", Toast.LENGTH_SHORT).show();
                finish();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Error al cargar tarea: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void guardarCambios() {
        String nuevoTitulo = edtTitle.getText().toString().trim();
        String nuevaDescripcion = edtDescription.getText().toString().trim();
        String nuevaPrioridad = spinnerPriority.getSelectedItem().toString();

        if (nuevoTitulo.isEmpty()) {
            edtTitle.setError("Título requerido");
            return;
        }

        db.collection("tasks").document(taskId)
                .update(
                        "title", nuevoTitulo,
                        "description", nuevaDescripcion,
                        "priority", nuevaPrioridad
                )
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Tarea actualizada", Toast.LENGTH_SHORT).show();
                    finish(); // Volvemos a TaskDetailActivity
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al actualizar: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}

package com.example.taskmanager.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.taskmanager.R;
import com.example.taskmanager.models.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskDetailActivity extends AppCompatActivity {

    private TextView taskTitle, taskDesc, taskPriority, taskFecha;
    private Switch estado;
    private ImageButton btnEditar, btnEliminar, btnVolver;

    private FirebaseFirestore db;
    private String taskId;
    private Task task;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);


        taskTitle = findViewById(R.id.taskTitle);
        taskDesc = findViewById(R.id.taskDesc);
        taskPriority = findViewById(R.id.taskPriority);
        taskFecha = findViewById(R.id.taskFecha);
        estado = findViewById(R.id.estado);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnVolver = findViewById(R.id.btnVolver);

        db = FirebaseFirestore.getInstance();
        taskId = getIntent().getStringExtra("taskId");

        if (taskId != null) {
            cargarTarea();
        } else {
            Toast.makeText(this, "ID de tarea no recibido", Toast.LENGTH_SHORT).show();
            finish();
        }


        btnVolver.setOnClickListener(v -> finish());


        estado.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (task != null) {
                db.collection("tasks").document(taskId)
                        .update("completed", isChecked)
                        .addOnSuccessListener(aVoid -> Toast.makeText(this, "Estado actualizado", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(this, "Error al actualizar: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });


        btnEliminar.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Confirmar eliminación")
                    .setMessage("¿Estás seguro de que querés eliminar esta tarea?")
                    .setPositiveButton("Eliminar", (dialog, which) -> {

                        db.collection("tasks").document(taskId)
                                .delete()
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "Tarea eliminada", Toast.LENGTH_SHORT).show();
                                    finish();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                                );

                    })
                    .setNegativeButton("Cancelar", (dialog, which) -> {
                        dialog.dismiss();
                    })
                    .show();
        });



        btnEditar.setOnClickListener(v -> {
            Intent i = new Intent(TaskDetailActivity.this, EditTaskActivity.class);
            i.putExtra("taskId", taskId);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarTarea();
    }

    private void cargarTarea() {
        DocumentReference docRef = db.collection("tasks").document(taskId);
        docRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                task = documentSnapshot.toObject(Task.class);
                if (task != null) {
                    taskTitle.setText(task.getTitle());
                    taskDesc.setText(task.getDescription());
                    taskPriority.setText("Prioridad: " + task.getPriority());
                    estado.setChecked(task.isCompleted());

                    long timestamp = task.getCreatedAt(); // milisegundos
                    Date date = new Date(timestamp);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    taskFecha.setText(sdf.format(date));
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
}

package com.example.taskmanager.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanager.R;
import com.example.taskmanager.adapters.TaskAdapter;
import com.example.taskmanager.models.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String userId;

    private TextView tabPendientes, tabCompletadas;
    private RecyclerView rv;
    private TaskAdapter adapter;

    private List<Task> listaPendientes = new ArrayList<>();
    private List<Task> listaCompletadas = new ArrayList<>();

    private ListenerRegistration listenerPendientes, listenerCompletadas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        tabPendientes = findViewById(R.id.tabPending);
        tabCompletadas = findViewById(R.id.tabCompleted);
        rv = findViewById(R.id.rvTasks);

        rv.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnCrear).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CreateTaskActivity.class))
        );

        findViewById(R.id.btnPerfil).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProfileActivity.class))
        );


        cargarListas();


        showPendientes();

        tabPendientes.setOnClickListener(v -> showPendientes());
        tabCompletadas.setOnClickListener(v -> showCompletadas());
    }

    private void cargarListas() {

        listenerPendientes = db.collection("tasks")
                .whereEqualTo("userId", userId)
                .whereEqualTo("completed", false)
                .addSnapshotListener((value, error) -> {
                    listaPendientes.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value) {
                            Task t = doc.toObject(Task.class);
                            if (t != null) {
                                t.setId(doc.getId());
                                listaPendientes.add(t);
                            }
                        }
                    }
                    if (adapter != null && rv.getAdapter() == adapter) {
                        adapter.notifyDataSetChanged();
                    }
                });

        listenerCompletadas = db.collection("tasks")
                .whereEqualTo("userId", userId)
                .whereEqualTo("completed", true)
                .addSnapshotListener((value, error) -> {
                    listaCompletadas.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value) {
                            Task t = doc.toObject(Task.class);
                            if (t != null) {
                                t.setId(doc.getId());
                                listaCompletadas.add(t);
                            }
                        }
                    }
                    if (adapter != null && rv.getAdapter() == adapter) {
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void showPendientes() {
        adapter = new TaskAdapter(this, listaPendientes, task -> {
            Intent i = new Intent(MainActivity.this, TaskDetailActivity.class);
            i.putExtra("taskId", task.getId());
            startActivity(i);
        });
        rv.setAdapter(adapter);

        tabPendientes.setBackgroundColor(
                ContextCompat.getColor(this, R.color.primary)
        );
        tabCompletadas.setBackgroundColor(
                ContextCompat.getColor(this, R.color.secondary)
        );

    }

    private void showCompletadas() {
        adapter = new TaskAdapter(this, listaCompletadas, task -> {
            Intent i = new Intent(MainActivity.this, TaskDetailActivity.class);
            i.putExtra("taskId", task.getId());
            startActivity(i);
        });
        rv.setAdapter(adapter);

        tabCompletadas.setBackgroundColor(
                ContextCompat.getColor(this, R.color.primary)
        );
        tabPendientes.setBackgroundColor(
                ContextCompat.getColor(this, R.color.secondary)
        );

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listenerPendientes != null) listenerPendientes.remove();
        if (listenerCompletadas != null) listenerCompletadas.remove();
    }
}

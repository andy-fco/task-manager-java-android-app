package com.example.taskmanager.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import com.example.taskmanager.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    ImageButton btnVolver, btnVer;
    Button btnCerrarSesion, btnCambiarPass, btnEliminarPerfil;
    TextView mailTxt, passTxt;

    boolean passVisible = false;
    String passwordReal = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        btnVolver = findViewById(R.id.btnVolver);
        btnVer = findViewById(R.id.btnVer);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        //btnCambiarPass = findViewById(R.id.btnCambiarPass);
        //btnEliminarPerfil = findViewById(R.id.btnEliminarPerfil);
        mailTxt = findViewById(R.id.mail);
        passTxt = findViewById(R.id.pass);
        ImageButton btnMenu;


        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            String email = user.getEmail();
            mailTxt.setText("E-mail: " + email);
        }

        passwordReal = getSharedPreferences("DATA", MODE_PRIVATE)
                .getString("password", "********");

        passTxt.setText("Contraseña: ********");

        btnVolver.setOnClickListener(v -> finish());

        btnVer.setOnClickListener(v -> {
            passVisible = !passVisible;

            if (passVisible) {
                passTxt.setText("Contraseña: " + passwordReal);
                btnVer.setImageResource(R.drawable.baseline_visibility_off_24);
            } else {
                passTxt.setText("Contraseña: ********");
                btnVer.setImageResource(R.drawable.baseline_visibility_24);
            }
        });

        btnMenu = findViewById(R.id.btnMenu);

        btnMenu.setOnClickListener(v -> {
            android.widget.PopupMenu popup = new android.widget.PopupMenu(ProfileActivity.this, btnMenu);
            popup.getMenu().add("Cambiar contraseña");
            popup.getMenu().add("Eliminar perfil");

            popup.setOnMenuItemClickListener(item -> {
                String title = item.getTitle().toString();

                if (title.equals("Cambiar contraseña")) {
                    showEditPasswordDialog();
                } else if (title.equals("Eliminar perfil")) {
                    showDeleteDialog();
                }
                return true;
            });

            popup.show();
        });


        btnCerrarSesion.setOnClickListener(v -> showLogoutDialog());

        //btnCambiarPass.setOnClickListener(v -> showEditPasswordDialog());

        //btnEliminarPerfil.setOnClickListener(v -> showDeleteDialog());
    }

    private void showLogoutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cerrar sesión");
        builder.setMessage("¿Seguro que querés cerrar sesión?");
        builder.setPositiveButton("Sí", (dialog, which) -> {
            FirebaseAuth.getInstance().signOut();

            getSharedPreferences("DATA", MODE_PRIVATE)
                    .edit()
                    .remove("password")
                    .apply();

            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void showEditPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Editar contraseña");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        builder.setView(input);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nuevaPass = input.getText().toString().trim();

            if (nuevaPass.length() < 6) {
                Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

            if (user != null) {
                user.updatePassword(nuevaPass).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {

                        getSharedPreferences("DATA", MODE_PRIVATE)
                                .edit()
                                .putString("password", nuevaPass)
                                .apply();

                        passTxt.setText("Contraseña: ********");
                        passwordReal = nuevaPass;

                        Toast.makeText(this, "Contraseña actualizada", Toast.LENGTH_SHORT).show();

                    } else {
                        Toast.makeText(this, "Error al actualizar contraseña", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void showDeleteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Eliminar perfil");
        builder.setMessage("Esta acción eliminará permanentemente tu cuenta. ¿Seguro que querés continuar?");

        builder.setPositiveButton("Eliminar", (dialog, which) -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

            if (user != null) {
                user.delete().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {

                        getSharedPreferences("DATA", MODE_PRIVATE)
                                .edit()
                                .clear()
                                .apply();

                        Toast.makeText(this, "Cuenta eliminada", Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
                        finish();

                    } else {
                        Toast.makeText(this, "Error: Tenés que volver a iniciar sesión para eliminar la cuenta", Toast.LENGTH_LONG).show();
                    }
                });
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }
}

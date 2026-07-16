package com.gabriel.estoqueapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.gabriel.estoqueapp.db.AppDatabase;
import com.gabriel.estoqueapp.model.User;
import com.gabriel.estoqueapp.util.PasswordUtils;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText editEmail;
    private TextInputEditText editSenha;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editEmail = findViewById(R.id.editEmail);
        editSenha = findViewById(R.id.editSenha);

        findViewById(R.id.buttonEntrar).setOnClickListener(v -> tentarLogin());
        findViewById(R.id.textIrParaCadastro).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void tentarLogin() {
        String email = textDe(editEmail);
        String senha = textDe(editSenha);

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(senha)) {
            Toast.makeText(this, R.string.msg_campos_obrigatorios, Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            User usuario = db.userDao().buscarPorEmail(email);

            boolean credenciaisValidas = usuario != null
                    && PasswordUtils.senhaConfere(senha, usuario.getSalt(), usuario.getSenhaHash());

            runOnUiThread(() -> {
                if (credenciaisValidas) {
                    startActivity(new Intent(LoginActivity.this, ProductListActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, R.string.msg_login_invalido, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private String textDe(TextInputEditText edit) {
        return edit.getText() == null ? "" : edit.getText().toString().trim();
    }
}

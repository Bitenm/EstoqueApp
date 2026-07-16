package com.gabriel.estoqueapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.gabriel.estoqueapp.db.AppDatabase;
import com.gabriel.estoqueapp.model.User;
import com.gabriel.estoqueapp.util.PasswordUtils;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText editNome;
    private TextInputEditText editEmail;
    private TextInputEditText editSenha;
    private TextInputEditText editConfirmarSenha;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        editNome = findViewById(R.id.editNome);
        editEmail = findViewById(R.id.editEmailCadastro);
        editSenha = findViewById(R.id.editSenhaCadastro);
        editConfirmarSenha = findViewById(R.id.editConfirmarSenha);

        findViewById(R.id.buttonCadastrar).setOnClickListener(v -> tentarCadastrar());
        findViewById(R.id.textJaTenhoConta).setOnClickListener(v -> finish());
    }

    private void tentarCadastrar() {
        String nome = textDe(editNome);
        String email = textDe(editEmail);
        String senha = textDe(editSenha);
        String confirmarSenha = textDe(editConfirmarSenha);

        if (TextUtils.isEmpty(nome) || TextUtils.isEmpty(email) || TextUtils.isEmpty(senha)) {
            Toast.makeText(this, R.string.msg_campos_obrigatorios, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.msg_email_invalido, Toast.LENGTH_SHORT).show();
            return;
        }

        if (senha.length() < 6) {
            Toast.makeText(this, R.string.msg_senha_curta, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!senha.equals(confirmarSenha)) {
            Toast.makeText(this, R.string.msg_senhas_diferentes, Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());

            if (db.userDao().buscarPorEmail(email) != null) {
                runOnUiThread(() ->
                        Toast.makeText(this, R.string.msg_email_existente, Toast.LENGTH_SHORT).show());
                return;
            }

            String salt = PasswordUtils.gerarSalt();
            String senhaHash = PasswordUtils.gerarHash(senha, salt);
            db.userDao().inserir(new User(nome, email, senhaHash, salt));

            runOnUiThread(() -> {
                Toast.makeText(this, R.string.msg_cadastro_sucesso, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                finish();
            });
        });
    }

    private String textDe(TextInputEditText edit) {
        return edit.getText() == null ? "" : edit.getText().toString().trim();
    }
}

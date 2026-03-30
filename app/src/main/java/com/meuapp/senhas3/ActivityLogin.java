package com.meuapp.senhas3;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.text.InputType;

public class ActivityLogin extends Activity {
    SharedPreferences prefs;
    EditText editSenha, editMaster;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        prefs = getSharedPreferences("login_prefs", MODE_PRIVATE);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 40, 40, 40);

        editSenha = new EditText(this);
        editSenha.setHint("Digite sua Senha de Acesso");
        editSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        
        editMaster = new EditText(this);
        editMaster.setHint("Palavra de Autorização (Para mudar senha)");
        editMaster.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);

        Button btnEntrar = new Button(this);
        btnEntrar.setText("ENTRAR NO APP");
        
        Button btnSalvar = new Button(this);
        btnSalvar.setText("CADASTRAR / MUDAR SENHA");

        layout.addView(editSenha);
        layout.addView(editMaster);
        layout.addView(btnEntrar);
        layout.addView(btnSalvar);
        setContentView(layout);

        btnEntrar.setOnClickListener(v -> {
            String senhaSalva = prefs.getString("senha", "");
            if (editSenha.getText().toString().equals(senhaSalva) && !senhaSalva.isEmpty()) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Acesso Negado!", Toast.LENGTH_SHORT).show();
            }
        });

        btnSalvar.setOnClickListener(v -> {
            if (editMaster.getText().toString().equals("Laura")) {
                prefs.edit().putString("senha", editSenha.getText().toString()).apply();
                Toast.makeText(this, "Senha atualizada!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Palavra incorreta!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Voltar para Senhas");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1) {
            finish(); // Fecha esta tela e volta para a anterior
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

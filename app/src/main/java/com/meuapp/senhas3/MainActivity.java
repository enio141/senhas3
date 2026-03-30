package com.meuapp.senhas3;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    DatabaseHelper db;
    EditText enome, esite, elogin, eemail, esenha, eobs, epesquisa;
    RadioButton rNome;
    ListView lista;
    ArrayAdapter<String> adapter;
    List<String> dadosLista;
    List<Integer> idsLista;
    int idSelecionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        db = new DatabaseHelper(this);
        enome = findViewById(R.id.edit_nome);
        esite = findViewById(R.id.edit_site);
        elogin = findViewById(R.id.edit_login);
        eemail = findViewById(R.id.edit_email);
        esenha = findViewById(R.id.edit_senha);
        eobs = findViewById(R.id.edit_obs);
        epesquisa = findViewById(R.id.edit_pesquisar);
        rNome = findViewById(R.id.radio_nome);
        lista = findViewById(R.id.listView);
        
        dadosLista = new ArrayList<>();
        idsLista = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, dadosLista);
        lista.setAdapter(adapter);

        atualizarLista("");

        findViewById(R.id.btn_novo).setOnClickListener(v -> {
            if(enome.getText().toString().isEmpty()) return;
            db.inserir(enome.getText().toString(), esite.getText().toString(), elogin.getText().toString(),
                       eemail.getText().toString(), esenha.getText().toString(), eobs.getText().toString());
            limparEAtualizar();
        });

        findViewById(R.id.btn_editar).setOnClickListener(v -> {
            if(idSelecionado != -1) {
                db.atualizar(idSelecionado, enome.getText().toString(), esite.getText().toString(), elogin.getText().toString(),
                           eemail.getText().toString(), esenha.getText().toString(), eobs.getText().toString());
                limparEAtualizar();
            }
        });

        findViewById(R.id.btn_excluir).setOnClickListener(v -> {
            if(idSelecionado != -1) {
                db.excluir(idSelecionado);
                limparEAtualizar();
            }
        });

        epesquisa.addTextChangedListener(new TextWatcher() {
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { atualizarLista(s.toString()); }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });

        lista.setOnItemClickListener((parent, view, position, id) -> {
            idSelecionado = idsLista.get(position);
            Cursor c = db.getRegistro(idSelecionado);
            if (c != null && c.moveToFirst()) {
                enome.setText(c.getString(c.getColumnIndexOrThrow("nome")));
                esite.setText(c.getString(c.getColumnIndexOrThrow("site")));
                elogin.setText(c.getString(c.getColumnIndexOrThrow("login")));
                eemail.setText(c.getString(c.getColumnIndexOrThrow("email")));
                esenha.setText(c.getString(c.getColumnIndexOrThrow("senha")));
                eobs.setText(c.getString(c.getColumnIndexOrThrow("obs")));
                c.close();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Menu Principal");
        menu.add(0, 2, 0, "Mudar Senha do App");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 2) {
            startActivity(new Intent(this, ActivityLogin.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void atualizarLista(String busca) {
        String tipo = (rNome != null && rNome.isChecked()) ? "nome" : "site";
        Cursor c = db.listarTudo(busca, tipo);

        dadosLista.clear();
        idsLista.clear();

        if (c.moveToFirst()) {
            do {
                idsLista.add(c.getInt(c.getColumnIndexOrThrow("_id")));
                dadosLista.add(c.getString(c.getColumnIndexOrThrow("dados")));
            } while (c.moveToNext());
        }
        int total = dadosLista.size();
        c.close();

        Toast.makeText(this, "Registros encontrados: " + total, Toast.LENGTH_SHORT).show();
        adapter.notifyDataSetChanged();
    }

    private void limparEAtualizar() {
        enome.setText(""); esite.setText(""); elogin.setText(""); eemail.setText(""); esenha.setText(""); eobs.setText("");
        idSelecionado = -1;
        atualizarLista("");
    }
}

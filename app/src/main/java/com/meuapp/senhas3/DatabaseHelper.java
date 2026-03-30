package com.meuapp.senhas3;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public DatabaseHelper(Context context) {
        super(context, "GerenciadorSenhas.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE senhas(_id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT, site TEXT, login TEXT, email TEXT, senha TEXT, obs TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS senhas");
        onCreate(db);
    }

    public void inserir(String nome, String site, String login, String email, String senha, String obs) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nome", nome); cv.put("site", site); cv.put("login", login);
        cv.put("email", email); cv.put("senha", senha); cv.put("obs", obs);
        db.insert("senhas", null, cv);
    }

    public void atualizar(int id, String nome, String site, String login, String email, String senha, String obs) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nome", nome); cv.put("site", site); cv.put("login", login);
        cv.put("email", email); cv.put("senha", senha); cv.put("obs", obs);
        db.update("senhas", cv, "_id=?", new String[]{String.valueOf(id)});
    }

    public void excluir(int id) {
        this.getWritableDatabase().delete("senhas", "_id=?", new String[]{String.valueOf(id)});
    }

    public Cursor getRegistro(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM senhas WHERE _id=?", new String[]{String.valueOf(id)});
    }

    public Cursor listarTudo(String busca, String tipoFiltro) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT _id, " +
                     "('Nome: ' || nome || ' | Site: ' || site || ' | Login: ' || login || ' | Senha: ' || senha || ' | Obs: ' || COALESCE(obs, '')) as dados " +
                     "FROM senhas";

        if (busca == null || busca.isEmpty()) {
            return db.rawQuery(sql, null);
        }

        if (tipoFiltro.equals("site")) {
            return db.rawQuery(sql + " WHERE site LIKE ?", new String[]{"%" + busca + "%"});
        } else {
            return db.rawQuery(sql + " WHERE nome LIKE ?", new String[]{"%" + busca + "%"});
        }
    }
}

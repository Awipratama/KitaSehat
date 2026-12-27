package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;
import android.app.DatePickerDialog;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.kitasehat.app.network.*;
import com.kitasehat.app.util.SessionManager;
import retrofit2.*;

public abstract class BaseActivity extends AppCompatActivity {
    
    protected interface Done { void ok(JsonObject r); }
    protected ApiService api() { return ApiClient.getService(this); }
    protected EditText edit(int id) { return findViewById(id); }
    protected void judul(String s) { ((TextView) findViewById(R.id.txtJudul)).setText(s); }
    protected void klik(int id, Runnable aksi) { findViewById(id).setOnClickListener(v -> aksi.run()); }
    protected void tanggal(int id) {
        klik(id, () -> {
            java.util.Calendar c = java.util.Calendar.getInstance();
            new DatePickerDialog(this, (d, y, m, hari) -> edit(id).setText(String.format(java.util.Locale.US, "%04d-%02d-%02d", y, m + 1, hari)),
                    c.get(1), c.get(2), c.get(5)).show();
        });
    }
    protected void card(LinearLayout daftar, String nama, String info, Runnable aksi) {
        android.view.View v = getLayoutInflater().inflate(R.layout.item_card, daftar, false);
        ((TextView) v.findViewById(R.id.txtNama)).setText(nama);
        ((TextView) v.findViewById(R.id.txtInfo)).setText(info);
        if (aksi != null) v.setOnClickListener(x -> aksi.run());
        daftar.addView(v);
    }
    protected static String val(EditText e) { return e.getText().toString().trim(); }
    protected static void put(JsonObject o, String k, EditText e) {
        String s = val(e);
        if (e.getInputType() == 0x2002) s = s.replace(',', '.');
        if (!s.isEmpty()) o.addProperty(k, s);
    }
    protected static String str(JsonObject o, String k) {
        JsonElement e = o == null ? null : o.get(k);
        return e == null || e.isJsonNull() ? "-" : e.getAsString();
    }
    protected static String day(JsonObject o, String k) {
        String s = str(o, k);
        return s.length() > 10 ? s.substring(0, 10) : s;
    }
    protected static JsonObject obj(JsonObject o, String k) {
        JsonElement e = o.get(k);
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
    }
    protected void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
    protected void logout() {
        new SessionManager(this).clear();
        startActivity(new Intent(this, LoginActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }
    protected void send(Call<JsonObject> call, View btn, Done done) {
        if (btn != null) btn.setEnabled(false);
        call.enqueue(new Callback<JsonObject>() {
            public void onResponse(Call<JsonObject> c, Response<JsonObject> r) {
                if (isFinishing() || isDestroyed()) return;
                if (btn != null) btn.setEnabled(true);
                if (r.isSuccessful() && r.body() != null) { done.ok(r.body()); return; }
                if (r.code() == 401) { logout(); return; }
                String msg = "Gagal (" + r.code() + ")";
                try { msg = str(JsonParser.parseString(r.errorBody().string()).getAsJsonObject(), "message"); }
                catch (Exception ignored) { }
                toast(msg);
            }
            public void onFailure(Call<JsonObject> c, Throwable t) {
                if (btn != null) btn.setEnabled(true);
                toast("Tidak bisa terhubung ke server");
            }
        });
    }
    protected void list(String path, LinearLayout daftar, java.util.function.Consumer<JsonObject> row) {
        Object tiket = new Object();
        daftar.setTag(tiket);
        daftar.removeAllViews();
        send(api().get(path), null, r -> {
            if (daftar.getTag() != tiket) return; // sudah ada permintaan yang lebih baru
            daftar.removeAllViews();
            for (JsonElement e : r.getAsJsonArray("data")) row.accept(e.getAsJsonObject());
            if (daftar.getChildCount() == 0) card(daftar, "Belum ada data", "", null);
        });
    }
}

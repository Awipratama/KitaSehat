package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class KegiatanActivity extends BaseActivity {
    @Override protected void onResume() { super.onResume(); load(); }
    private void load() {
        String jenis = getIntent().getStringExtra("jenis");
        screen("Kegiatan " + jenis.replace('_', ' '));
        button("+ Jadwal baru", () -> {
            screen("Jadwal baru");
            EditText tgl = date("Tanggal"), ket = input("Keterangan (opsional)", 1);
            Button[] b = new Button[1];
            b[0] = button("Simpan", () -> {
                JsonObject o = new JsonObject();
                o.addProperty("jenis", jenis); put(o, "tanggal", tgl); put(o, "keterangan", ket);
                send(api().post("kegiatan", o), b[0], r -> load());
            });
        });
        list("kegiatan?per_page=100&jenis=" + jenis, k -> {
            if (k == null) { text("Belum ada jadwal."); return; }
            card(day(k, "tanggal") + "\n" + str(k, "keterangan") + "\nDiperiksa: " + str(k, "pemeriksaan_count"),
                () -> startActivity(new Intent(this, WargaActivity.class)
                        .putExtra("jenis", jenis).putExtra("id_kegiatan", str(k, "id_kegiatan"))));
        });
    }
}

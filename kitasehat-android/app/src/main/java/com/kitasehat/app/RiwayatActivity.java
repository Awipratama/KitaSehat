package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class RiwayatActivity extends BaseActivity {
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        screen("Riwayat pemeriksaan");
        text("Ketuk data untuk menambah tindak lanjut.");
        list("pemeriksaan?per_page=100", p -> {
            if (p == null) { text("Belum ada data."); return; }
            String nama = str(obj(p, "warga"), "nama");
            card(nama + "\n" + str(p, "kategori") + " \u00b7 " + day(obj(p, "kegiatan"), "tanggal")
                    + "\nBB " + str(p, "berat_badan") + " kg \u00b7 TB " + str(p, "tinggi_badan") + " cm", () -> {
                screen("Tindak lanjut: " + nama);
                EditText des = input("Deskripsi", 1), tgl = date("Tanggal");
                Button[] b = new Button[1];
                b[0] = button("Simpan", () -> {
                    JsonObject o = new JsonObject();
                    put(o, "deskripsi", des); put(o, "tanggal", tgl);
                    send(api().post("pemeriksaan/" + str(p, "id_pemeriksaan") + "/tindak-lanjut", o), b[0],
                            r -> { toast("Tersimpan"); finish(); });
                });
            });
        });
    }
}

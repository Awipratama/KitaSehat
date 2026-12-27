package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class PemeriksaanActivity extends BaseActivity {
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        Intent i = getIntent();
        String jenis = i.getStringExtra("jenis");
        screen("Periksa " + i.getStringExtra("nama"));
        EditText bb = number("Berat badan (kg)"), tb = number("Tinggi badan (cm)");
        String[] f = jenis.equals("balita") ? new String[]{"lingkar_kepala", "lingkar_lengan"}
                : jenis.equals("remaja") ? new String[]{"lingkar_lengan", "lingkar_perut", "gula_darah"}
                : jenis.equals("ibu_hamil") ? new String[]{"usia_kehamilan", "tekanan_sistolik", "tekanan_diastolik", "lingkar_lengan_atas"}
                : new String[]{"tekanan_sistolik", "tekanan_diastolik", "gula_darah"};
        EditText[] d = new EditText[f.length];
        for (int n = 0; n < f.length; n++) d[n] = number(f[n].replace('_', ' '));
        EditText cat = input("Catatan", 1);
        Button[] b = new Button[1];
        b[0] = button("Simpan pemeriksaan", () -> {
            JsonObject o = new JsonObject(), det = new JsonObject();
            o.addProperty("id_kegiatan", i.getStringExtra("id_kegiatan"));
            o.addProperty("id_warga", i.getStringExtra("id_warga"));
            o.addProperty("kategori", jenis);
            put(o, "berat_badan", bb); put(o, "tinggi_badan", tb); put(o, "catatan", cat);
            for (int n = 0; n < f.length; n++) put(det, f[n], d[n]);
            o.add("detail", det);
            send(api().post("pemeriksaan", o), b[0], r -> { toast("Tersimpan"); finish(); });
        });
    }
}

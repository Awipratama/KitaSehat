package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class PemeriksaanActivity extends BaseActivity {
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_pemeriksaan);
        Intent i = getIntent();
        String jenis = i.getStringExtra("jenis");
        judul("Periksa " + i.getStringExtra("nama"));
        int[] f = jenis.equals("balita") ? new int[]{R.id.lingkar_kepala, R.id.lingkar_lengan}
                : jenis.equals("remaja") ? new int[]{R.id.lingkar_lengan, R.id.lingkar_perut, R.id.gula_darah}
                : jenis.equals("ibu_hamil") ? new int[]{R.id.usia_kehamilan, R.id.tekanan_sistolik, R.id.tekanan_diastolik, R.id.lingkar_lengan_atas}
                : new int[]{R.id.tekanan_sistolik, R.id.tekanan_diastolik, R.id.gula_darah};
        for (int id : f) findViewById(id).setVisibility(android.view.View.VISIBLE);
        findViewById(R.id.btnSimpan).setOnClickListener(v -> {
            JsonObject o = new JsonObject(), det = new JsonObject();
            o.addProperty("id_kegiatan", i.getStringExtra("id_kegiatan"));
            o.addProperty("id_warga", i.getStringExtra("id_warga"));
            o.addProperty("kategori", jenis);
            put(o, "berat_badan", edit(R.id.berat_badan));
            put(o, "tinggi_badan", edit(R.id.tinggi_badan));
            put(o, "catatan", edit(R.id.inCatatan));
            // id di XML sama dengan nama field API
            for (int id : f) put(det, getResources().getResourceEntryName(id), edit(id));
            o.add("detail", det);
            send(api().post("pemeriksaan", o), v, r -> { toast("Tersimpan"); finish(); });
        });
    }
}

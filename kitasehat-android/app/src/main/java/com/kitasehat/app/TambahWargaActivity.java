package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;

public class TambahWargaActivity extends BaseActivity {
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_tambah_warga);
        tanggal(R.id.inTglLahir);
        findViewById(R.id.btnSimpan).setOnClickListener(v -> {
            JsonObject o = new JsonObject();
            put(o, "nama", edit(R.id.inNama));
            put(o, "nik", edit(R.id.inNik));
            put(o, "tgl_lahir", edit(R.id.inTglLahir));
            put(o, "alamat", edit(R.id.inAlamat));
            int pilih = ((RadioGroup) findViewById(R.id.rgKelamin)).getCheckedRadioButtonId();
            if (pilih != -1) o.addProperty("kelamin", pilih == R.id.rbLaki ? "laki_laki" : "perempuan");
            send(api().post("warga", o), v, r -> { toast("Warga disimpan"); finish(); });
        });
    }
}

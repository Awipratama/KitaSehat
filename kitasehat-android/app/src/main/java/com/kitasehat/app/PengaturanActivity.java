package com.kitasehat.app;

import android.os.Bundle;
import com.google.gson.JsonObject;

public class PengaturanActivity extends BaseActivity {
    private String versi() {
        try { return getPackageManager().getPackageInfo(getPackageName(), 0).versionName; }
        catch (Exception e) { return "-"; }
    }

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_pengaturan);
        android.widget.TextView profil = findViewById(R.id.txtProfil);
        send(api().get("me"), null, r -> {
            JsonObject u = obj(r, "data"), p = obj(u, "posyandu");
            profil.setText(str(u, "nama") + "\n" + str(u, "email")
                    + "\nPeran: " + str(u, "peran").replace('_', ' ')
                    + "\nPosyandu: " + str(p, "nama") + "\nDesa: " + str(p, "desa"));
        });
        ((android.widget.TextView) findViewById(R.id.txtVersi)).setText("Versi aplikasi: " + versi());
        klik(R.id.btnKeluar, () -> new android.app.AlertDialog.Builder(this)
                .setMessage("Keluar dari akun?").setNegativeButton("Batal", null)
                .setPositiveButton("Keluar", (d, w) -> send(api().post("logout", new JsonObject()), null, r -> logout()))
                .show());
    }
}

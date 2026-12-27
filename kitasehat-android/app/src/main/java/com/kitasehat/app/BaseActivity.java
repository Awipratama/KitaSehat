package com.kitasehat.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import com.google.gson.*;
import android.app.DatePickerDialog;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.kitasehat.app.network.*;
import com.kitasehat.app.util.SessionManager;
import retrofit2.*;

public abstract class BaseActivity extends AppCompatActivity {
    
    protected LinearLayout box;
    protected interface Done { void ok(JsonObject r); }
    protected ApiService api() { return ApiClient.getService(this); }
    protected int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    protected void screen(String title) {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(getColor(R.color.pk_cream));
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(24), dp(20), dp(32));
        sv.addView(box);
        setContentView(sv);
        TextView t = text(title);
        t.setTextSize(24); t.setTextColor(getColor(R.color.pk_primary));
    }
    private <T extends View> T add(T v) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(12);
        box.addView(v, p);
        return v;
    }
    protected TextView text(String s) {
        TextView t = add(new TextView(this));
        t.setText(s); t.setTextColor(getColor(R.color.pk_text_dark));
        return t;
    }
    protected TextView card(String s, Runnable click) {
        TextView t = text(s);
        GradientDrawable g = new GradientDrawable();
        g.setColor(getColor(R.color.white)); g.setCornerRadius(dp(16));
        g.setStroke(dp(1), getColor(R.color.border));
        t.setBackground(g); t.setTextSize(16); t.setPadding(dp(16), dp(16), dp(16), dp(16));
        if (click != null) t.setOnClickListener(v -> click.run());
        return t;
    }
    protected EditText input(String hint, int type) {
        EditText e = add(new EditText(this));
        e.setHint(hint); e.setInputType(type);
        return e;
    }
    protected EditText number(String hint) { return input(hint, 0x2002); }
    protected EditText date(String hint) {
        EditText e = input(hint, 0);
        e.setFocusable(false);
        e.setOnClickListener(v -> {
            java.util.Calendar c = java.util.Calendar.getInstance();
            new DatePickerDialog(this, (d, y, m, day) -> e.setText(String.format(java.util.Locale.US, "%04d-%02d-%02d", y, m + 1, day)),
                    c.get(1), c.get(2), c.get(5)).show();
        });
        return e;
    }
    protected MaterialButton button(String s, Runnable click) {
        MaterialButton b = add(new MaterialButton(this));
        b.setText(s); b.setOnClickListener(v -> click.run());
        return b;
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
    protected void list(String path, java.util.function.Consumer<JsonObject> row) {
        send(api().get(path), null, r -> {
            JsonArray a = r.getAsJsonArray("data");
            if (a.size() == 0) row.accept(null);
            for (JsonElement e : a) row.accept(e.getAsJsonObject());
        });
    }
}

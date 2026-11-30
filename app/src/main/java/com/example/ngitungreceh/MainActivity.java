package com.example.ngitungreceh;

import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.OnBackPressedCallback;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;

public class MainActivity extends ComponentActivity {

    private WebView webView;
    private AdView adView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ===== AdMob =====
        MobileAds.initialize(this, initializationStatus -> {});
        adView = findViewById(R.id.adView);
        adView.loadAd(new AdRequest.Builder().build());

        // ===== WebView =====
        webView = findViewById(R.id.webView);
        Button btnPengingat = findViewById(R.id.btnPengingat);

        WebSettings pengaturan = webView.getSettings();
        pengaturan.setJavaScriptEnabled(true);
        pengaturan.setDomStorageEnabled(true);
        webView.setWebViewClient(new WebViewClient());

        webView.addJavascriptInterface(new PenghubungWebsite(), "Android");
        webView.loadUrl("https://hotelmantap.freedev.app/");

        btnPengingat.setOnClickListener(v -> aturJamPengingat());

        mintaIzinNotifikasi();

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    // ===== Lifecycle untuk AdView =====
    @Override
    protected void onPause() {
        if (adView != null) {
            adView.pause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adView != null) {
            adView.resume();
        }
    }

    @Override
    protected void onDestroy() {
        if (adView != null) {
            adView.destroy();
        }
        super.onDestroy();
    }

    // ===== Pengingat =====
    private void aturJamPengingat() {
        SharedPreferences pref = getSharedPreferences(
                ReminderScheduler.PREF,
                MODE_PRIVATE
        );

        int jam = pref.getInt("jam", 20);
        int menit = pref.getInt("menit", 0);

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, jamPilihan, menitPilihan) -> {
                    pref.edit()
                            .putInt("jam", jamPilihan)
                            .putInt("menit", menitPilihan)
                            .apply();

                    ReminderScheduler.jadwalkan(this, false);

                    Toast.makeText(
                            this,
                            String.format("Pengingat diatur pukul %02d:%02d", jamPilihan, menitPilihan),
                            Toast.LENGTH_LONG
                    ).show();
                },
                jam,
                menit,
                true
        );

        dialog.setTitle("Atur Jam Pengingat Gaji");
        dialog.show();
    }

    private void mintaIzinNotifikasi() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                    101
            );
        }
    }

    // ===== Jembatan JavaScript =====
    public class PenghubungWebsite {

        @JavascriptInterface
        public void dataGajiBerhasilDisimpan() {
            runOnUiThread(() -> {
                getSharedPreferences(ReminderScheduler.PREF, MODE_PRIVATE)
                        .edit()
                        .putString("tanggal_input", ReminderScheduler.tanggalHariIni())
                        .apply();

                ReminderScheduler.jadwalkan(MainActivity.this, true);
            });
        }
    }
}
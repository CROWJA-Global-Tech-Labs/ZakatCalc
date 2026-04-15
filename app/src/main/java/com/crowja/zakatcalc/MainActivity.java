package com.crowja.zakatcalc;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.crowja.zakatcalc.databinding.ActivityMainBinding;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;

import java.text.NumberFormat;
import java.util.Collections;
import java.util.Locale;

/**
 * ZakatCalc — zakat maal calculator.
 * Nisab = 85 g × gold price/gram. Zakat = 2.5% of wealth when wealth ≥ nisab.
 * Haul (1 lunar year) assumed met in this MVP.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AdGate adGate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        MobileAds.setRequestConfiguration(
                new RequestConfiguration.Builder()
                        .setTestDeviceIds(Collections.singletonList(AdRequest.DEVICE_ID_EMULATOR))
                        .build());
        MobileAds.initialize(this, s -> {});
        binding.adView.loadAd(new AdRequest.Builder().build());

        adGate = new AdGate(this, AdGate.TEST_INTERSTITIAL_UNIT);
        adGate.preload();

        binding.btnCalc.setOnClickListener(v -> calculate());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_privacy) {
            startActivity(new Intent(this, PrivacyActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void calculate() {
        double wealth = parseOr(binding.etWealth.getText().toString(), 0.0);
        double goldPrice = parseOr(binding.etGold.getText().toString(), 80.0);
        double nisab = 85.0 * goldPrice;
        double zakat = wealth >= nisab ? wealth * 0.025 : 0.0;

        binding.tvNisab.setText(getString(R.string.nisab_fmt, fmt(nisab)));
        binding.tvResult.setText(zakat > 0
                ? getString(R.string.zakat_due_fmt, fmt(zakat))
                : getString(R.string.below_nisab));

        // Natural transition → attempt gated interstitial.
        adGate.maybeShow();
    }

    private double parseOr(String s, double fallback) {
        try { return Double.parseDouble(s); } catch (NumberFormatException e) { return fallback; }
    }

    private String fmt(double v) {
        return NumberFormat.getCurrencyInstance(Locale.getDefault()).format((long) v);
    }
}

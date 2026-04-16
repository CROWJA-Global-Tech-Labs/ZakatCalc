package com.crowja.zakatcalc;

import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.TextView;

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
 * ZakatCalc — multi-asset zakat maal calculator.
 * Total wealth = cash + savings + (gold grams × price/gram) + receivables.
 * Nisab = 85 g × price/gram. Zakat = 2.5% of total wealth when total ≥ nisab.
 * Haul (1 lunar year) assumed met.
 */
public class MainActivity extends AppCompatActivity {

    private static final double GOLD_DEFAULT = 80.0; // fallback price/gram (arbitrary)

    private ActivityMainBinding binding;
    private AdGate adGate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        MobileAds.setRequestConfiguration(new RequestConfiguration.Builder()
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
        double cash = parse(binding.etCash.getText().toString(), 0);
        double savings = parse(binding.etSavings.getText().toString(), 0);
        double goldGrams = parse(binding.etGoldGrams.getText().toString(), 0);
        double goldPrice = parse(binding.etGoldPrice.getText().toString(), GOLD_DEFAULT);
        double receivables = parse(binding.etReceivables.getText().toString(), 0);
        double investments = parse(binding.etInvestments.getText().toString(), 0);

        double goldValue = goldGrams * goldPrice;
        double totalWealth = cash + savings + goldValue + receivables + investments;
        double nisab = 85.0 * goldPrice;
        double zakat = totalWealth >= nisab ? totalWealth * 0.025 : 0.0;

        binding.tvTotalWealth.setText(fmt(totalWealth));
        binding.tvNisab.setText(fmt(nisab));
        binding.tvZakat.setText(fmt(zakat));
        binding.tvStatus.setText(totalWealth >= nisab
                ? R.string.above_nisab : R.string.below_nisab);

        renderBreakdown(cash, savings, goldValue, receivables, investments, totalWealth);

        adGate.maybeShow();
    }

    private static double parse(String s, double fallback) {
        try { return Double.parseDouble(s); } catch (NumberFormatException e) { return fallback; }
    }

    private String fmt(double v) {
        return NumberFormat.getCurrencyInstance(Locale.getDefault()).format((long) v);
    }

    private void renderBreakdown(double cash, double savings, double goldValue,
                                  double receivables, double investments, double totalWealth) {
        binding.breakdownList.removeAllViews();
        if (totalWealth <= 0) return;

        String[] names = {
                getString(R.string.asset_cash),
                getString(R.string.asset_savings),
                getString(R.string.asset_gold),
                getString(R.string.asset_receivables),
                getString(R.string.asset_investments)
        };
        double[] values = { cash, savings, goldValue, receivables, investments };

        for (int i = 0; i < names.length; i++) {
            if (values[i] <= 0) continue;
            double pct = values[i] / totalWealth * 100.0;
            String line = getString(R.string.breakdown_pct, names[i], fmt(values[i]), pct);

            TextView tv = new TextView(this);
            tv.setText(line);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            tv.setTextColor(getResources().getColor(R.color.text_primary));
            int pad = dp(4);
            tv.setPadding(0, pad, 0, pad);
            binding.breakdownList.addView(tv);
        }
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics());
    }
}

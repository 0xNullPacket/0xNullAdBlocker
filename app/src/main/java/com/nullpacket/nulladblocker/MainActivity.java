package com.nullpacket.nulladblocker;

import android.content.Intent;
import android.graphics.Color;
import android.net.VpnService;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private EditText dnsInput;
    private EditText domainTestInput;
    private TextView statusText;
    private TextView testResultText;
    private Button toggleBtn;
    private DomainFilter localFilter;

    private final ActivityResultLauncher<Intent> vpnPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    startShieldVpn();
                } else {
                    statusText.setText("VPN izni verilmedi.");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        localFilter = new DomainFilter();
        localFilter.loadFromAssets(this, "hosts_ads.txt");

        int bg = Color.parseColor("#0B0B0D");
        int card = Color.parseColor("#16161B");
        int orange = Color.parseColor("#FF6A00");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        root.setPadding(48, 84, 48, 48);

        TextView title = new TextView(this);
        title.setText("0xNullAdBlocker");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24f);
        root.addView(title);

        statusText = new TextView(this);
        statusText.setTextColor(Color.LTGRAY);
        statusText.setPadding(0, 16, 0, 24);
        root.addView(statusText);

        dnsInput = new EditText(this);
        dnsInput.setText("94.140.14.14");
        dnsInput.setHint("Upstream DNS (AdGuard: 94.140.14.14)");
        dnsInput.setTextColor(Color.WHITE);
        dnsInput.setHintTextColor(Color.GRAY);
        dnsInput.setBackgroundColor(card);
        dnsInput.setPadding(32, 24, 32, 24);
        root.addView(dnsInput);

        toggleBtn = new Button(this);
        toggleBtn.setBackgroundColor(orange);
        toggleBtn.setTextColor(Color.BLACK);
        toggleBtn.setOnClickListener(v -> {
            if (ShieldVpnService.isRunning) {
                stopShieldVpn();
            } else {
                requestOrStartVpn();
            }
        });
        root.addView(toggleBtn);

        domainTestInput = new EditText(this);
        domainTestInput.setText("pagead2.googlesyndication.com");
        domainTestInput.setHint("Test domaini (ör. doubleclick.net)");
        domainTestInput.setTextColor(Color.WHITE);
        domainTestInput.setHintTextColor(Color.GRAY);
        domainTestInput.setBackgroundColor(card);
        domainTestInput.setPadding(32, 24, 32, 24);
        root.addView(domainTestInput);

        Button testBtn = new Button(this);
        testBtn.setText("REKLAM LİSTESİNDE TEST ET");
        testBtn.setBackgroundColor(card);
        testBtn.setTextColor(orange);
        testBtn.setOnClickListener(v -> {
            String host = domainTestInput.getText().toString().trim();
            boolean blocked = localFilter.shouldBlock(host);
            testResultText.setTextColor(blocked ? orange : Color.GREEN);
            testResultText.setText((blocked ? "ENGELLENDİ: " : "TEMİZ: ")
                    + host + " | Toplam test engeli: " + localFilter.getBlockedCount());
        });
        root.addView(testBtn);

        testResultText = new TextView(this);
        testResultText.setText("Hazır • hosts_ads.txt yüklendi");
        testResultText.setTextColor(Color.LTGRAY);
        testResultText.setPadding(0, 20, 0, 0);
        root.addView(testResultText);

        setContentView(root);
        refreshUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUi();
    }

    private void requestOrStartVpn() {
        Intent prepare = VpnService.prepare(this);
        if (prepare != null) {
            vpnPermissionLauncher.launch(prepare);
        } else {
            startShieldVpn();
        }
    }

    private void startShieldVpn() {
        Intent intent = new Intent(this, ShieldVpnService.class);
        intent.setAction(ShieldVpnService.ACTION_START);
        intent.putExtra(ShieldVpnService.EXTRA_DNS, dnsInput.getText().toString().trim());
        startService(intent);
        toggleBtn.postDelayed(this::refreshUi, 250);
    }

    private void stopShieldVpn() {
        Intent intent = new Intent(this, ShieldVpnService.class);
        intent.setAction(ShieldVpnService.ACTION_STOP);
        startService(intent);
        stopService(intent);
        toggleBtn.postDelayed(this::refreshUi, 250);
    }

    private void refreshUi() {
        if (ShieldVpnService.isRunning) {
            toggleBtn.setText("DURDUR");
            statusText.setText("Aktif • DNS: " + dnsInput.getText().toString().trim());
        } else {
            toggleBtn.setText("BAŞLAT");
            statusText.setText("Pasif • Hazır");
        }
    }
}

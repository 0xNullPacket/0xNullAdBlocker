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
    private TextView statusText;
    private Button toggleBtn;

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

        int bg = Color.parseColor("#0B0B0D");
        int card = Color.parseColor("#16161B");
        int orange = Color.parseColor("#FF6A00");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        int pad = 48;
        root.setPadding(pad, pad * 2, pad, pad);

        TextView title = new TextView(this);
        title.setText("0xNullAdBlocker");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24f);
        root.addView(title);

        dnsInput = new EditText(this);
        dnsInput.setText("94.140.14.14");
        dnsInput.setHint("Upstream DNS (ör. 94.140.14.14)");
        dnsInput.setTextColor(Color.WHITE);
        dnsInput.setHintTextColor(Color.GRAY);
        dnsInput.setBackgroundColor(card);
        dnsInput.setPadding(32, 28, 32, 28);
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

        statusText = new TextView(this);
        statusText.setTextColor(Color.LTGRAY);
        statusText.setPadding(0, 32, 0, 0);
        root.addView(statusText);

        setContentView(root);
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
        intent.putExtra(ShieldVpnService.EXTRA_DNS, dnsInput.getText().toString().trim());
        startService(intent);
        refreshUi();
    }

    private void stopShieldVpn() {
        stopService(new Intent(this, ShieldVpnService.class));
        refreshUi();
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

package com.nullpacket.nulladblocker;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.VpnService;
import android.os.Bundle;
import android.view.Gravity;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final int C_BG = Color.parseColor("#07070A");
    private static final int C_CARD = Color.parseColor("#111218");
    private static final int C_CARD_ALT = Color.parseColor("#191B24");
    private static final int C_ORANGE = Color.parseColor("#FF6A00");
    private static final int C_CYAN = Color.parseColor("#00E5FF");
    private static final int C_PINK = Color.parseColor("#FF2A85");
    private static final int C_GREEN = Color.parseColor("#22E584");
    private static final int C_MUTED = Color.parseColor("#8E95A8");

    private EditText dnsInput;
    private EditText domainTestInput;
    private TextView statusBadge;
    private TextView statusDetail;
    private TextView counterText;
    private TextView logView;
    private Button toggleBtn;
    private DomainFilter localFilter;
    private ValueAnimator rgbAnimator;
    private long blockedSessionCount = 0;

    private final ActivityResultLauncher<Intent> vpnPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    startShieldVpn();
                } else {
                    appendLog("WARN", "VPN izni reddedildi.");
                    refreshUi();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        localFilter = new DomainFilter();
        localFilter.loadFromAssets(this, "hosts_ads.txt");

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(C_BG);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(28), dp(18), dp(32));
        scroll.addView(root);

        // Üst Başlık
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleBox.setLayoutParams(titleLp);

        TextView title = new TextView(this);
        title.setText("0xNullAdBlocker");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        titleBox.addView(title);

        TextView sub = new TextView(this);
        sub.setText("DNS Sinkhole • RGB Engine");
        sub.setTextColor(C_MUTED);
        sub.setTextSize(12f);
        titleBox.addView(sub);

        statusBadge = new TextView(this);
        statusBadge.setText("PASİF");
        statusBadge.setTextSize(11f);
        statusBadge.setTypeface(Typeface.DEFAULT_BOLD);
        statusBadge.setPadding(dp(12), dp(6), dp(12), dp(6));
        statusBadge.setBackground(pillDrawable(Color.parseColor("#241812"), C_ORANGE));
        statusBadge.setTextColor(C_ORANGE);

        header.addView(titleBox);
        header.addView(statusBadge);
        root.addView(header);

        addGap(root, 16);

        // RGB Kenarlı Hero Kontrol Kartı
        RgbGlowBorderDrawable heroBorder = new RgbGlowBorderDrawable(dp(22), dp(2.2f));
        LinearLayout heroCard = new LinearLayout(this);
        heroCard.setOrientation(LinearLayout.VERTICAL);
        heroCard.setBackground(heroBorder);
        heroCard.setPadding(dp(18), dp(18), dp(18), dp(18));

        statusDetail = new TextView(this);
        statusDetail.setText("Yerel tünel hazır • AdGuard DNS hedefi ayarlı");
        statusDetail.setTextColor(Color.WHITE);
        statusDetail.setTextSize(14f);
        heroCard.addView(statusDetail);

        addGap(heroCard, 6);

        counterText = new TextView(this);
        counterText.setText("Engellenen Test: 0  |  Mod: DNS+Filter");
        counterText.setTextColor(C_CYAN);
        counterText.setTextSize(12f);
        counterText.setTypeface(Typeface.MONOSPACE);
        heroCard.addView(counterText);

        addGap(heroCard, 14);

        toggleBtn = new Button(this);
        toggleBtn.setTextSize(15f);
        toggleBtn.setTypeface(Typeface.DEFAULT_BOLD);
        toggleBtn.setPadding(dp(16), dp(14), dp(16), dp(14));
        toggleBtn.setOnClickListener(v -> {
            if (ShieldVpnService.isRunning) {
                stopShieldVpn();
            } else {
                requestOrStartVpn();
            }
        });
        heroCard.addView(toggleBtn);
        root.addView(heroCard);

        startRgbAnimation(heroBorder);

        addGap(root, 16);

        // Upstream DNS Kartı
        LinearLayout dnsCard = createGlassCard();
        dnsCard.addView(sectionLabel("UPSTREAM DNS"));
        addGap(dnsCard, 8);

        HorizontalScrollView chipScroll = new HorizontalScrollView(this);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(this);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.addView(dnsChip("AdGuard", "94.140.14.14"));
        chipRow.addView(dnsChip("Cloudflare", "1.1.1.1"));
        chipRow.addView(dnsChip("Quad9", "9.9.9.9"));
        chipScroll.addView(chipRow);
        dnsCard.addView(chipScroll);

        addGap(dnsCard, 10);

        dnsInput = createInput("94.140.14.14", "Özel DNS IP gir");
        dnsCard.addView(dnsInput);
        root.addView(dnsCard);

        addGap(root, 14);

        // Domain Test & Allowlist Kartı
        LinearLayout testCard = createGlassCard();
        testCard.addView(sectionLabel("REKLAM / TRACKER TESTİ"));
        addGap(testCard, 8);

        domainTestInput = createInput("pagead2.googlesyndication.com", "Domain gir (ör. doubleclick.net)");
        testCard.addView(domainTestInput);
        addGap(testCard, 10);

        LinearLayout testBtnRow = new LinearLayout(this);
        testBtnRow.setOrientation(LinearLayout.HORIZONTAL);

        Button testBtn = new Button(this);
        testBtn.setText("TEST ET");
        testBtn.setTextColor(Color.BLACK);
        testBtn.setTypeface(Typeface.DEFAULT_BOLD);
        testBtn.setBackground(pillDrawable(C_ORANGE, C_ORANGE));
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, dp(46), 1f);
        tLp.setMarginEnd(dp(8));
        testBtn.setLayoutParams(tLp);
        testBtn.setOnClickListener(v -> runDomainTest());

        Button allowBtn = new Button(this);
        allowBtn.setText("ALLOWLIST");
        allowBtn.setTextColor(C_CYAN);
        allowBtn.setTypeface(Typeface.DEFAULT_BOLD);
        allowBtn.setBackground(pillDrawable(C_CARD_ALT, C_CYAN));
        LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(0, dp(46), 0.7f);
        allowBtn.setLayoutParams(aLp);
        allowBtn.setOnClickListener(v -> {
            String host = domainTestInput.getText().toString().trim();
            if (!host.isEmpty()) {
                localFilter.addAllow(host);
                appendLog("ALLOW", host + " beyaz listeye eklendi.");
            }
        });

        testBtnRow.addView(testBtn);
        testBtnRow.addView(allowBtn);
        testCard.addView(testBtnRow);
        root.addView(testCard);

        addGap(root, 14);

        // Canlı Log Konsolu
        LinearLayout logCard = createGlassCard();
        logCard.addView(sectionLabel("SİSTEM GÜNLÜĞÜ"));
        addGap(logCard, 8);

        logView = new TextView(this);
        logView.setTextColor(Color.parseColor("#C7D0E0"));
        logView.setTextSize(11.5f);
        logView.setTypeface(Typeface.MONOSPACE);
        logView.setBackgroundColor(Color.parseColor("#0A0B0F"));
        logView.setPadding(dp(12), dp(12), dp(12), dp(12));
        logView.setText("");
        logCard.addView(logView);
        root.addView(logCard);

        setContentView(scroll);
        appendLog("INIT", "hosts_ads.txt yüklendi. Hazır.");
        refreshUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUi();
    }

    @Override
    protected void onDestroy() {
        if (rgbAnimator != null) {
            rgbAnimator.cancel();
        }
        super.onDestroy();
    }

    private void runDomainTest() {
        String host = domainTestInput.getText().toString().trim();
        if (host.isEmpty()) {
            appendLog("WARN", "Test için domain gir.");
            return;
        }
        boolean blocked = localFilter.shouldBlock(host);
        if (blocked) {
            blockedSessionCount++;
            appendLog("DROP", host + " engellendi (0.0.0.0)");
        } else {
            appendLog("PASS", host + " temiz / izinli.");
        }
        counterText.setText("Engellenen Test: " + blockedSessionCount + "  |  Mod: DNS+Filter");
    }

    private Button dnsChip(String label, String ip) {
        Button chip = new Button(this);
        chip.setText(label + " • " + ip);
        chip.setTextSize(11.5f);
        chip.setTextColor(Color.WHITE);
        chip.setAllCaps(false);
        chip.setBackground(pillDrawable(C_CARD_ALT, Color.parseColor("#2E3344")));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(36));
        lp.setMarginEnd(dp(8));
        chip.setLayoutParams(lp);
        chip.setOnClickListener(v -> {
            dnsInput.setText(ip);
            appendLog("DNS", label + " (" + ip + ") seçildi.");
        });
        return chip;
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
        String dns = dnsInput.getText().toString().trim();
        if (dns.isEmpty()) dns = "94.140.14.14";
        Intent intent = new Intent(this, ShieldVpnService.class);
        intent.setAction(ShieldVpnService.ACTION_START);
        intent.putExtra(ShieldVpnService.EXTRA_DNS, dns);
        startService(intent);
        appendLog("VPN", "Başlatıldı -> DNS " + dns);
        toggleBtn.postDelayed(this::refreshUi, 250);
    }

    private void stopShieldVpn() {
        Intent stopIntent = new Intent(this, ShieldVpnService.class);
        stopIntent.setAction(ShieldVpnService.ACTION_STOP);
        startService(stopIntent);
        stopService(new Intent(this, ShieldVpnService.class));
        ShieldVpnService.isRunning = false;
        appendLog("VPN", "Durduruldu ve tünel kapatıldı.");
        toggleBtn.postDelayed(this::refreshUi, 250);
    }

    private void refreshUi() {
        String dns = dnsInput.getText().toString().trim();
        if (dns.isEmpty()) dns = "94.140.14.14";

        if (ShieldVpnService.isRunning) {
            toggleBtn.setText("DURDUR");
            toggleBtn.setTextColor(Color.WHITE);
            toggleBtn.setBackground(pillDrawable(Color.parseColor("#B81D3B"), C_PINK));
            statusBadge.setText("AKTİF");
            statusBadge.setTextColor(C_GREEN);
            statusBadge.setBackground(pillDrawable(Color.parseColor("#0F2A1E"), C_GREEN));
            statusDetail.setText("Koruma açık • Upstream DNS: " + dns);
        } else {
            toggleBtn.setText("BAŞLAT");
            toggleBtn.setTextColor(Color.BLACK);
            toggleBtn.setBackground(pillDrawable(C_ORANGE, C_ORANGE));
            statusBadge.setText("PASİF");
            statusBadge.setTextColor(C_ORANGE);
            statusBadge.setBackground(pillDrawable(Color.parseColor("#241812"), C_ORANGE));
            statusDetail.setText("Yerel tünel hazır • Hedef DNS: " + dns);
        }
    }

    private void appendLog(String tag, String msg) {
        String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        String line = "[" + time + "] [" + tag + "] " + msg;
        String current = logView.getText().toString();
        String next = current.isEmpty() ? line : line + "\n" + current;
        String[] lines = next.split("\n");
        if (lines.length > 14) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 14; i++) {
                if (i > 0) sb.append("\n");
                sb.append(lines[i]);
            }
            next = sb.toString();
        }
        logView.setText(next);
    }

    private void startRgbAnimation(RgbGlowBorderDrawable drawable) {
        rgbAnimator = ValueAnimator.ofFloat(0f, 360f);
        rgbAnimator.setDuration(4200L);
        rgbAnimator.setRepeatCount(ValueAnimator.INFINITE);
        rgbAnimator.setInterpolator(new LinearInterpolator());
        rgbAnimator.addUpdateListener(anim -> drawable.setAngle((float) anim.getAnimatedValue()));
        rgbAnimator.start();
    }

    private LinearLayout createGlassCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(pillDrawable(C_CARD, Color.parseColor("#242836")));
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        return card;
    }

    private EditText createInput(String defaultVal, String hint) {
        EditText et = new EditText(this);
        et.setText(defaultVal);
        et.setHint(hint);
        et.setTextColor(Color.WHITE);
        et.setHintTextColor(C_MUTED);
        et.setTextSize(13.5f);
        et.setSingleLine(true);
        et.setBackground(pillDrawable(C_CARD_ALT, Color.parseColor("#2C3142")));
        et.setPadding(dp(14), dp(12), dp(14), dp(12));
        return et;
    }

    private TextView sectionLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(C_ORANGE);
        tv.setTextSize(11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private GradientDrawable pillDrawable(int fillColor, int strokeColor) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setCornerRadius(dp(16));
        gd.setStroke(dp(1.2f), strokeColor);
        return gd;
    }

    private void addGap(LinearLayout parent, int dip) {
        TextView spacer = new TextView(this);
        spacer.setHeight(dp(dip));
        parent.addView(spacer);
    }

    private int dp(float val) {
        return Math.round(val * getResources().getDisplayMetrics().density);
    }

    private static final class RgbGlowBorderDrawable extends Drawable {
        private final float radius;
        private final float strokeWidth;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Matrix matrix = new Matrix();
        private final int[] colors = {
                Color.parseColor("#FF6A00"),
                Color.parseColor("#FF2A85"),
                Color.parseColor("#7A5CFF"),
                Color.parseColor("#00E5FF"),
                Color.parseColor("#FF6A00")
        };
        private float angle = 0f;

        RgbGlowBorderDrawable(float radius, float strokeWidth) {
            this.radius = radius;
            this.strokeWidth = strokeWidth;
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(Color.parseColor("#101117"));
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(strokeWidth);
        }

        void setAngle(float deg) {
            this.angle = deg;
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) return;

            float half = strokeWidth / 2f;
            rect.set(bounds.left + half, bounds.top + half, bounds.right - half, bounds.bottom - half);

            SweepGradient shader = new SweepGradient(rect.centerX(), rect.centerY(), colors, null);
            matrix.reset();
            matrix.setRotate(angle, rect.centerX(), rect.centerY());
            shader.setLocalMatrix(matrix);
            strokePaint.setShader(shader);

            canvas.drawRoundRect(rect, radius, radius, fillPaint);
            canvas.drawRoundRect(rect, radius, radius, strokePaint);
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            strokePaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            strokePaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}

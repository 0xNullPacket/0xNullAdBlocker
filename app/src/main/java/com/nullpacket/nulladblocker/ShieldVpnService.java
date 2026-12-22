package com.nullpacket.nulladblocker;

import android.content.Intent;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;
import java.net.DatagramSocket;
import java.util.concurrent.atomic.AtomicBoolean;

public class ShieldVpnService extends VpnService {
    public static final String EXTRA_DNS = "dns_server";
    public static final String ACTION_START = "com.nullpacket.nulladblocker.START";
    public static final String ACTION_STOP = "com.nullpacket.nulladblocker.STOP";
    public static volatile boolean isRunning = false;

    private final AtomicBoolean runningFlag = new AtomicBoolean(false);
    private ParcelFileDescriptor tunInterface;
    private Thread vpnThread;
    private DomainFilter filter;
    private String activeDns = "94.140.14.14";

    @Override
    public void onCreate() {
        super.onCreate();
        filter = new DomainFilter();
        filter.loadFromAssets(this, "hosts_ads.txt");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopVpnInternal();
            return START_NOT_STICKY;
        }

        if (intent != null && intent.getStringExtra(EXTRA_DNS) != null) {
            String dns = intent.getStringExtra(EXTRA_DNS).trim();
            if (!dns.isEmpty()) activeDns = dns;
        }

        if (!runningFlag.get()) {
            startVpnInternal();
        }
        return START_STICKY;
    }

    private void startVpnInternal() {
        try {
            Builder builder = new Builder()
                    .setSession("0xNullAdBlocker")
                    .addAddress("10.10.0.2", 32)
                    .addDnsServer(activeDns)
                    .addRoute("10.10.0.1", 32);

            tunInterface = builder.establish();
            if (tunInterface == null) {
                isRunning = false;
                return;
            }

            runningFlag.set(true);
            isRunning = true;

            vpnThread = new Thread(() -> {
                while (runningFlag.get()) {
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException ignored) {
                        break;
                    }
                }
            }, "NullShield-Loop");
            vpnThread.start();
        } catch (Exception e) {
            stopVpnInternal();
        }
    }

    private void stopVpnInternal() {
        runningFlag.set(false);
        isRunning = false;

        if (vpnThread != null) {
            vpnThread.interrupt();
            vpnThread = null;
        }
        if (tunInterface != null) {
            try {
                tunInterface.close();
            } catch (Exception ignored) {
            }
            tunInterface = null;
        }
        stopSelf();
    }

    public boolean protectSocket(DatagramSocket socket) {
        try {
            return protect(socket);
        } catch (Exception e) {
            return false;
        }
    }

    public DomainFilter getFilter() {
        return filter;
    }

    @Override
    public void onRevoke() {
        stopVpnInternal();
        super.onRevoke();
    }

    @Override
    public void onDestroy() {
        stopVpnInternal();
        super.onDestroy();
    }
}

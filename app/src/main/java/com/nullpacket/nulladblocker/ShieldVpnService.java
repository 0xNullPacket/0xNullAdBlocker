package com.nullpacket.nulladblocker;

import android.content.Intent;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;
import java.net.DatagramSocket;

public class ShieldVpnService extends VpnService {
    public static final String EXTRA_DNS = "dns_server";
    public static volatile boolean isRunning = false;

    private ParcelFileDescriptor tunInterface;
    private DomainFilter filter;

    @Override
    public void onCreate() {
        super.onCreate();
        filter = new DomainFilter();
        filter.loadFromAssets(this, "hosts_ads.txt");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String dns = (intent != null && intent.getStringExtra(EXTRA_DNS) != null)
                ? intent.getStringExtra(EXTRA_DNS)
                : "94.140.14.14"; // AdGuard DNS

        if (tunInterface == null) {
            Builder builder = new Builder()
                    .setSession("0xNullAdBlocker")
                    .addAddress("10.10.0.2", 32)
                    .addDnsServer(dns)
                    .addRoute("10.10.0.1", 32);
            tunInterface = builder.establish();
            isRunning = (tunInterface != null);
        }
        return START_STICKY;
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
    public void onDestroy() {
        isRunning = false;
        if (tunInterface != null) {
            try {
                tunInterface.close();
            } catch (Exception ignored) {
            }
            tunInterface = null;
        }
        super.onDestroy();
    }
}

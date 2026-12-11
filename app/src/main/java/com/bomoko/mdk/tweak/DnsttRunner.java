package com.bomoko.mdk.tweak;

import android.content.Context;
import android.content.SharedPreferences;
import com.socks.ultrasshservice.config.Settings;
import java.io.File;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.List;

/** Lance dnstt-client (libdnstt.so) en local et redirige le tunnel SSH vers 127.0.0.1:port. */
public class DnsttRunner {
    private static Process proc;

    /** @return null si OK (ou si aucun mode DNS), sinon un message d'erreur. */
    public static synchronized String startIfNeeded(Context c) {
        SharedPreferences d = c.getSharedPreferences("mdk_dns", 0);
        if (!d.getBoolean("active", false)) return null;
        stop(c);

        File bin = new File(c.getApplicationInfo().nativeLibraryDir, "libdnstt.so");
        if (!bin.exists()) return "Client DNS absent : recompilez l'APK via GitHub Actions";
        String domain = d.getString("domain", ""), key = d.getString("pubkey", "");
        if (domain.isEmpty() || key.isEmpty()) return "Domaine NS et clé publique requis";

        try {
            int port;
            try (ServerSocket s = new ServerSocket(0)) { port = s.getLocalPort(); }
            boolean fast = d.getString("mode", "SLOWDNS").equals("FASTDNS");
            String res = d.getString("resolver", "").trim();
            List<String> cmd = new ArrayList<>();
            cmd.add(bin.getAbsolutePath());
            if (fast) { cmd.add("-doh"); cmd.add(res.isEmpty() ? "https://8.8.8.8/dns-query" : res); }
            else { cmd.add("-udp"); cmd.add(res.isEmpty() ? "8.8.8.8:53" : res); }
            cmd.add("-pubkey"); cmd.add(key);
            cmd.add(domain); cmd.add("127.0.0.1:" + port);

            ProcessBuilder pb = new ProcessBuilder(cmd).redirectErrorStream(true);
            pb.environment().put("SSL_CERT_DIR", "/system/etc/security/cacerts");
            proc = pb.start();
            drain(proc);
            Thread.sleep(800);
            try { proc.exitValue(); proc = null; return "Le client DNS s'est arrêté (vérifiez NS / clé)"; }
            catch (IllegalThreadStateException running) { /* ok */ }

            SharedPreferences.Editor e = new Settings(c).getPrefsPrivate().edit();
            e.putString(Settings.SERVIDOR_KEY, "127.0.0.1").putString(Settings.SERVIDOR_PORTA_KEY, String.valueOf(port)).apply();
            return null;
        } catch (Exception ex) {
            return "Erreur client DNS : " + ex.getMessage();
        }
    }

    public static synchronized void stop(Context c) {
        if (proc != null) { proc.destroy(); proc = null; }
    }

    private static void drain(final Process p) {
        new Thread(() -> { try { while (p.getInputStream().read() != -1) { } } catch (Exception ignored) {} }).start();
    }
}

package com.bomoko.mdk.tweak;

import android.content.Context;
import android.content.SharedPreferences;
import com.socks.ultrasshservice.config.Settings;

/** Écrit un tweak dans la config du service. DIRECT/HTTP/SSL/SSL PROXY sont gérés ; les modes DNS/UDP non. */
public class TweakApply {
    public static boolean isSupported(Tweak t) {
        return !t.mode.equals("UDPQ");
    }

    public static void apply(Context c, Tweak t) {
        SharedPreferences.Editor e = new Settings(c).getPrefsPrivate().edit();
        SharedPreferences.Editor d = c.getSharedPreferences("mdk_dns", 0).edit();
        d.putBoolean("active", t.mode.equals("SLOWDNS") || t.mode.equals("FASTDNS"));
        d.putString("mode", t.mode).putString("domain", t.nameserver).putString("pubkey", t.pubkey).putString("resolver", t.proxy).apply();
        switch (t.mode) {
            case "HTTP":
                e.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_PROXY);
                break;
            case "SSL PROXY":
                e.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_PROXY);
                e.putString(Settings.CUSTOM_SNI, t.sni);
                break;
            case "SSL":
                e.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_SSLTUNNEL);
                e.putString(Settings.CUSTOM_SNI, t.sni);
                break;
            case "SLOWDNS":
            case "FASTDNS":
                e.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_DIRECT);
                break;
            default: // DIRECT
                e.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_DIRECT);
        }
        if (t.mode.equals("HTTP") || t.mode.equals("SSL PROXY")) {
            String[] hp = t.proxy.split(":");
            e.putString(Settings.PROXY_IP_KEY, hp[0]);
            if (hp.length > 1) e.putString(Settings.PROXY_PORTA_KEY, hp[1]);
            e.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, false);
            e.putString(Settings.CUSTOM_PAYLOAD_KEY, t.payload);
        }
        e.apply();
    }
}

package com.bomoko.mdk.tweak;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.provider.Settings;
import java.io.File;

/** Contrôles appliqués avant de lancer un tweak. Retourne null si OK, sinon le message d'erreur. */
public class TweakChecks {
    public static String hwid(Context c) {
        return Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ANDROID_ID);
    }

    public static boolean isRooted() {
        String[] paths = {"/system/bin/su", "/system/xbin/su", "/sbin/su", "/system/app/Superuser.apk"};
        for (String p : paths) if (new File(p).exists()) return true;
        return false;
    }

    public static boolean onMobileData(Context c) {
        ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo ni = cm == null ? null : cm.getActiveNetworkInfo();
        return ni != null && ni.getType() == ConnectivityManager.TYPE_MOBILE;
    }

    public static String validate(Context c, Tweak t, String enteredPassword, String allowedHwid) {
        if (t.expire && System.currentTimeMillis() > t.expireAt) return "Ce tweak a expiré";
        if (t.hwid && !hwid(c).equals(allowedHwid)) return "Appareil non autorisé (HWID)";
        if (t.password && !t.passwordValue.equals(enteredPassword)) return "Mot de passe incorrect";
        if (t.mobileOnly && !onMobileData(c)) return "Données mobiles uniquement";
        if (t.blockRoot && isRooted()) return "Appareils rootés bloqués";
        return null;
    }
}

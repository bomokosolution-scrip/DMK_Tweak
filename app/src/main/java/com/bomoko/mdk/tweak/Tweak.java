package com.bomoko.mdk.tweak;

import org.json.JSONException;
import org.json.JSONObject;

public class Tweak {
    public static final String[] MODES = {"DIRECT", "HTTP", "SSL", "SSL PROXY", "SLOWDNS", "FASTDNS", "UDPQ"};

    public String name = "", message = "", mode = "DIRECT";
    public String sni = "", payload = "", proxy = "", nameserver = "", pubkey = "";
    public boolean expire, hwid, password, mobileOnly, blockRoot;
    public long expireAt;          // millisecondes
    public String passwordValue = "", hwidValue = "";

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("name", name).put("message", message).put("mode", mode)
         .put("sni", sni).put("payload", payload).put("proxy", proxy)
         .put("nameserver", nameserver).put("pubkey", pubkey)
         .put("expire", expire).put("expireAt", expireAt)
         .put("hwid", hwid).put("hwidValue", hwidValue).put("password", password).put("passwordValue", passwordValue)
         .put("mobileOnly", mobileOnly).put("blockRoot", blockRoot);
        return o;
    }

    public static Tweak fromJson(JSONObject o) {
        Tweak t = new Tweak();
        t.name = o.optString("name"); t.message = o.optString("message");
        t.mode = o.optString("mode", "DIRECT"); t.sni = o.optString("sni");
        t.payload = o.optString("payload"); t.proxy = o.optString("proxy");
        t.nameserver = o.optString("nameserver"); t.pubkey = o.optString("pubkey");
        t.expire = o.optBoolean("expire"); t.expireAt = o.optLong("expireAt");
        t.hwid = o.optBoolean("hwid"); t.hwidValue = o.optString("hwidValue"); t.password = o.optBoolean("password");
        t.passwordValue = o.optString("passwordValue");
        t.mobileOnly = o.optBoolean("mobileOnly"); t.blockRoot = o.optBoolean("blockRoot");
        return t;
    }
}

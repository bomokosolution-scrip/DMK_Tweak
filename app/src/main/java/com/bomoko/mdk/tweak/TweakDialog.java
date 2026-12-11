package com.bomoko.mdk.tweak;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import com.bomoko.mdk.R;
import java.util.Calendar;

public class TweakDialog {
    public static void show(final Context ctx) { show(ctx, null); }
    public static void show(final Context ctx, final Runnable onSaved) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.dialog_add_tweak, null);
        final AlertDialog dlg = new AlertDialog.Builder(ctx).setView(v).create();

        final EditText name = v.findViewById(R.id.tw_name), msg = v.findViewById(R.id.tw_message),
                sni = v.findViewById(R.id.tw_sni), payload = v.findViewById(R.id.tw_payload),
                proxy = v.findViewById(R.id.tw_proxy), ns = v.findViewById(R.id.tw_nameserver),
                key = v.findViewById(R.id.tw_pubkey), pass = v.findViewById(R.id.tw_password);
        final Spinner mode = v.findViewById(R.id.tw_mode);
        final CheckBox cExp = v.findViewById(R.id.tw_expire), cHw = v.findViewById(R.id.tw_hwid),
                cPw = v.findViewById(R.id.tw_pwlock), cMob = v.findViewById(R.id.tw_mobile),
                cRoot = v.findViewById(R.id.tw_root);
        final long[] expireAt = {0};

        final View lSni = v.findViewById(R.id.tw_sni_box), lPay = v.findViewById(R.id.tw_payload_box),
                lProxy = v.findViewById(R.id.tw_proxy_box), lDns = v.findViewById(R.id.tw_dns_box);

        mode.setAdapter(new ArrayAdapter<>(ctx, android.R.layout.simple_spinner_dropdown_item, Tweak.MODES));
        mode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View view, int pos, long id) {
                String m = Tweak.MODES[pos];
                boolean ssl = m.equals("SSL") || m.equals("SSL PROXY");
                lSni.setVisibility(ssl ? View.VISIBLE : View.GONE);
                lPay.setVisibility(m.equals("HTTP") || m.equals("SSL PROXY") ? View.VISIBLE : View.GONE);
                lProxy.setVisibility(m.equals("HTTP") || m.equals("SSL PROXY") ? View.VISIBLE : View.GONE);
                boolean dns = m.equals("SLOWDNS") || m.equals("FASTDNS");
                lDns.setVisibility(dns ? View.VISIBLE : View.GONE);
                lProxy.setVisibility(dns || m.equals("HTTP") || m.equals("SSL PROXY") ? View.VISIBLE : View.GONE);
                if (dns) proxy.setHint(m.equals("FASTDNS") ? "Résolveur DoH (ex: https://8.8.8.8/dns-query)" : "Résolveur UDP (ex: 8.8.8.8:53)");
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        cExp.setOnClickListener(x -> {
            if (!cExp.isChecked()) {
                expireAt[0] = 0;
                cExp.setText("Set Expiration Date");
                return;
            }
            final Calendar c = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(ctx, (view, y, m, d) -> {
                new TimePickerDialog(ctx, (tv, h, min) -> {
                    Calendar e = Calendar.getInstance();
                    e.set(y, m, d, h, min, 0);
                    expireAt[0] = e.getTimeInMillis();
                    cExp.setText(String.format(java.util.Locale.US, "Expiration: %04d-%02d-%02d-%02d-%02d", y, m + 1, d, h, min));
                }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dp.setOnCancelListener(di -> { cExp.setChecked(false); expireAt[0] = 0; });
            dp.show();
        });
        cPw.setOnCheckedChangeListener((b, on) -> pass.setVisibility(on ? View.VISIBLE : View.GONE));

        v.findViewById(R.id.tw_save).setOnClickListener(x -> {
            if (name.getText().toString().trim().isEmpty()) { name.setError("Requis"); return; }
            if (cExp.isChecked() && expireAt[0] == 0) { Toast.makeText(ctx, "Choisissez la date d'expiration", Toast.LENGTH_SHORT).show(); return; }
            Tweak t = new Tweak();
            t.name = name.getText().toString().trim();
            t.message = msg.getText().toString();
            t.mode = Tweak.MODES[mode.getSelectedItemPosition()];
            t.sni = sni.getText().toString().trim();
            t.payload = payload.getText().toString();
            t.proxy = proxy.getText().toString().trim();
            t.nameserver = ns.getText().toString().trim();
            t.pubkey = key.getText().toString().trim();
            t.expire = cExp.isChecked(); t.expireAt = expireAt[0];
            t.hwid = cHw.isChecked(); t.hwidValue = TweakChecks.hwid(ctx); t.password = cPw.isChecked();
            t.passwordValue = pass.getText().toString();
            t.mobileOnly = cMob.isChecked(); t.blockRoot = cRoot.isChecked();
            TweakStore.add(ctx, t); if (onSaved != null) onSaved.run();
            Toast.makeText(ctx, "Tweak enregistré", Toast.LENGTH_SHORT).show();
            dlg.dismiss();
        });
        dlg.show();
    }
}

package com.bomoko.mdk.tweak;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.Html;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class TweakListDialog {
    public static void show(final Activity act) {
        final List<Tweak> list = TweakStore.load(act);
        List<String> names = new ArrayList<>();
        for (Tweak t : list) names.add(t.name + "  [" + t.mode + "]");

        AlertDialog.Builder b = new AlertDialog.Builder(act).setTitle("Tweaks")
                .setPositiveButton("Add Tweak", (d, w) -> TweakDialog.show(act, () -> show(act)))
                .setNegativeButton("Fermer", null);
        if (list.isEmpty()) b.setMessage("Aucun tweak. Appuyez sur Add Tweak.");
        else b.setItems(names.toArray(new String[0]), (d, i) -> select(act, list.get(i)));
        b.show();
    }

    private static void select(final Activity act, final Tweak t) {
        if (!TweakApply.isSupported(t)) {
            Toast.makeText(act, "Mode " + t.mode + " pas encore disponible", Toast.LENGTH_LONG).show();
            return;
        }
        if (t.password) {
            final EditText pw = new EditText(act);
            pw.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            new AlertDialog.Builder(act).setTitle("Mot de passe").setView(pw)
                    .setPositiveButton("OK", (d, w) -> finish(act, t, pw.getText().toString()))
                    .setNegativeButton("Annuler", null).show();
        } else finish(act, t, "");
    }

    private static void finish(final Activity act, Tweak t, String pw) {
        String err = TweakChecks.validate(act, t, pw, t.hwidValue);
        if (err != null) { Toast.makeText(act, err, Toast.LENGTH_LONG).show(); return; }
        TweakApply.apply(act, t);
        if (!t.message.isEmpty())
            new AlertDialog.Builder(act).setTitle(t.name).setMessage(Html.fromHtml(t.message))
                    .setPositiveButton("OK", (d, w) -> act.recreate()).show();
        else { Toast.makeText(act, "Tweak appliqué : " + t.name, Toast.LENGTH_SHORT).show(); act.recreate(); }
    }
}

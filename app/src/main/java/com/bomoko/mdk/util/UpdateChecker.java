package com.bomoko.mdk.util;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import com.bomoko.mdk.R;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * MDK - Bomoko Solution
 * Surveille en continu le JSON Pastebin : la boite de dialogue apparait / disparait
 * automatiquement, sans redemarrer l'application. Telechargement + installation in-app.
 */
public class UpdateChecker {

	public static final String UPDATE_URL = "https://pastebin.com/raw/SziYmbkc";
	private static final long POLL_MS = 8000;

	private static final Handler H = new Handler(Looper.getMainLooper());
	private static Activity act;
	private static boolean running, fetching, downloading;
	private static AlertDialog dialog;
	private static String shownKey;
	private static JSONObject current;
	private static File apk;
	private static TextView percent;
	private static ProgressBar bar;
	private static Button btn;

	private static final Runnable POLL = new Runnable() {
		@Override
		public void run() {
			if (!running) return;
			fetch();
			H.postDelayed(this, POLL_MS);
		}
	};

	/** A appeler dans onResume */
	public static void start(Activity a) {
		act = a;
		running = true;
		H.removeCallbacks(POLL);
		H.post(POLL);
	}

	/** A appeler dans onPause */
	public static void stop() {
		running = false;
		H.removeCallbacks(POLL);
		downloading = false;
		if (dialog != null) { try { dialog.dismiss(); } catch (Exception e) {} }
		dialog = null; shownKey = null; act = null;
	}

	private static void fetch() {
		if (fetching) return;
		fetching = true;
		new Thread(new Runnable() {
			@Override
			public void run() {
				HttpURLConnection c = null;
				try {
					c = (HttpURLConnection) new URL(UPDATE_URL + "?t=" + System.currentTimeMillis()).openConnection();
					c.setConnectTimeout(7000);
					c.setReadTimeout(7000);
					c.setUseCaches(false);
					c.setRequestProperty("Cache-Control", "no-cache");
					BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
					StringBuilder sb = new StringBuilder();
					String l;
					while ((l = br.readLine()) != null) sb.append(l).append('\n');
					br.close();
					String raw = sb.toString().trim();
					if (raw.startsWith("\uFEFF")) raw = raw.substring(1);
					final String json = raw;
					H.post(new Runnable() { public void run() { onResult(json); } });
				} catch (Exception e) {
					// reseau indisponible : on garde l'etat actuel
				} finally {
					if (c != null) c.disconnect();
					fetching = false;
				}
			}
		}).start();
	}

	private static void onResult(String json) {
		if (!running || act == null || act.isFinishing()) return;
		try {
			JSONObject o = new JSONObject(json);
			int installed = act.getPackageManager().getPackageInfo(act.getPackageName(), 0).versionCode;
			if (o.optInt("version_code", 0) <= installed) {
				hide(); // pastebin modifie : plus de mise a jour -> la boite disparait
				return;
			}
			if (dialog != null && json.equals(shownKey)) return; // deja affichee, identique
			if (downloading) return;
			hide();
			show(o, json);
		} catch (Exception e) {}
	}

	private static void hide() {
		if (dialog != null) { try { dialog.dismiss(); } catch (Exception e) {} }
		dialog = null; shownKey = null;
	}

	private static void show(JSONObject o, String key) {
		current = o;
		shownKey = key;
		apk = new File(new File(act.getCacheDir(), "updates"), "MDK-" + o.optInt("version_code") + ".apk");

		View v = LayoutInflater.from(act).inflate(R.layout.dialog_update, null);
		((TextView) v.findViewById(R.id.update_title)).setText(o.optString("title", "Mise à jour disponible"));
		((TextView) v.findViewById(R.id.update_version)).setText("v" + o.optString("version_name", ""));
		StringBuilder msg = new StringBuilder(o.optString("message", ""));
		JSONArray list = o.optJSONArray("changelog");
		if (list != null && list.length() > 0) {
			if (msg.length() > 0) msg.append("\n\n");
			for (int i = 0; i < list.length(); i++) msg.append("•  ").append(list.optString(i)).append('\n');
		}
		((TextView) v.findViewById(R.id.update_message)).setText(msg.toString().trim());
		bar = (ProgressBar) v.findViewById(R.id.update_progress);
		percent = (TextView) v.findViewById(R.id.update_percent);
		btn = (Button) v.findViewById(R.id.update_now);

		if (apk.exists() && apk.length() > 0) setReady(); else setIdle();

		btn.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				if (apk.exists() && apk.length() > 0 && !downloading) install(); else download();
			}
		});

		dialog = new AlertDialog.Builder(act).setView(v).setCancelable(false).create();
		dialog.setCanceledOnTouchOutside(false);
		dialog.show();
		if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
	}

	private static void setIdle() {
		btn.setEnabled(true); btn.setText("Télécharger");
		bar.setVisibility(View.GONE); percent.setVisibility(View.GONE);
	}

	private static void setReady() {
		btn.setEnabled(true); btn.setText("Installer");
		bar.setVisibility(View.VISIBLE); bar.setIndeterminate(false); bar.setProgress(100);
		percent.setVisibility(View.VISIBLE); percent.setText("Téléchargé - prêt à installer");
	}

	private static void download() {
		final String url = current.optString("download_url", "");
		if (url.length() == 0) { Toast.makeText(act, "Lien de téléchargement manquant", Toast.LENGTH_LONG).show(); return; }
		downloading = true;
		btn.setEnabled(false); btn.setText("Téléchargement...");
		bar.setVisibility(View.VISIBLE); bar.setIndeterminate(true); bar.setProgress(0);
		percent.setVisibility(View.VISIBLE); percent.setText("0 %");

		new Thread(new Runnable() {
			@Override
			public void run() {
				HttpURLConnection c = null;
				File part = new File(apk.getParentFile(), apk.getName() + ".part");
				try {
					apk.getParentFile().mkdirs();
					c = (HttpURLConnection) new URL(url).openConnection();
					c.setConnectTimeout(15000);
					c.setReadTimeout(20000);
					c.setInstanceFollowRedirects(true);
					final long total = c.getContentLength();
					InputStream in = c.getInputStream();
					FileOutputStream out = new FileOutputStream(part);
					byte[] buf = new byte[16384];
					long done = 0; int n; int last = -1;
					while (downloading && (n = in.read(buf)) != -1) {
						out.write(buf, 0, n);
						done += n;
						final int p = total > 0 ? (int) (done * 100 / total) : -1;
						if (p != last) {
							last = p;
							final long d = done;
							H.post(new Runnable() { public void run() { progress(p, d, total); } });
						}
					}
					out.close(); in.close();
					if (!downloading) { part.delete(); return; }
					apk.delete();
					part.renameTo(apk);
					H.post(new Runnable() { public void run() { downloading = false; if (btn != null) { setReady(); install(); } } });
				} catch (Exception e) {
					part.delete();
					H.post(new Runnable() { public void run() {
						downloading = false;
						if (btn != null) { setIdle(); btn.setText("Réessayer"); }
						if (act != null) Toast.makeText(act, "Échec du téléchargement", Toast.LENGTH_LONG).show();
					} });
				} finally {
					if (c != null) c.disconnect();
				}
			}
		}).start();
	}

	private static void progress(int p, long done, long total) {
		if (bar == null) return;
		if (p >= 0) {
			bar.setIndeterminate(false); bar.setProgress(p);
			percent.setText(p + " %  (" + (done / 1048576) + " / " + (total / 1048576) + " Mo)");
		} else {
			percent.setText((done / 1048576) + " Mo");
		}
	}

	private static void install() {
		if (act == null || !apk.exists()) return;
		try {
			if (Build.VERSION.SDK_INT >= 26 && !act.getPackageManager().canRequestPackageInstalls()) {
				Toast.makeText(act, "Autorisez l'installation pour MDK, puis revenez à l'application", Toast.LENGTH_LONG).show();
				act.startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
					Uri.parse("package:" + act.getPackageName())));
				return;
			}
			Uri uri = FileProvider.getUriForFile(act, act.getPackageName() + ".fileprovider", apk);
			Intent i = new Intent(Intent.ACTION_VIEW);
			i.setDataAndType(uri, "application/vnd.android.package-archive");
			i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
			act.startActivity(i);
		} catch (Exception e) {
			Toast.makeText(act, "Impossible de lancer l'installation", Toast.LENGTH_LONG).show();
		}
	}
}

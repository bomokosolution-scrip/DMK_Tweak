package com.bomoko.mdk;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import com.bomoko.mdk.R;
import com.bomoko.mdk.BuildConfig;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.DialogFragment;
import android.view.Menu;
import android.view.MenuItem;
import android.content.Intent;
import androidx.fragment.app.FragmentManager;
import android.widget.Toast;
import android.view.View;
import android.content.Context;
import androidx.appcompat.widget.SwitchCompat;
import android.widget.CompoundButton;
import com.bomoko.mdk.util.Utils;
import android.util.Log;
import android.widget.TextView;
import androidx.core.view.GravityCompat;
import android.widget.EditText;
import com.google.android.material.textfield.TextInputEditText;
import com.bomoko.mdk.DrawerLog;
import androidx.drawerlayout.widget.DrawerLayout;
import android.net.Uri;
import android.widget.Button;
import com.bomoko.mdk.SocksHttpApp;
import android.widget.CheckBox;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import com.bomoko.mdk.activities.ConfigGeralActivity;
import android.view.LayoutInflater;
import android.content.pm.PackageManager;
import android.text.Html;
import androidx.appcompat.app.AlertDialog;
import android.content.pm.PackageInfo;
import com.socks.ultrasshservice.util.SkProtect;
import com.socks.ultrasshservice.logger.SkStatus;
import android.content.ServiceConnection;
import android.content.ComponentName;
import android.os.IBinder;
import android.widget.LinearLayout;
import com.bomoko.mdk.fragments.ProxyRemoteDialogFragment;
import android.annotation.TargetApi;
import android.os.Build;
import android.net.VpnService;
import android.content.ActivityNotFoundException;
import android.app.Activity;
import com.socks.ultrasshservice.logger.ConnectionStatus;
import android.os.Handler;
import androidx.core.content.ContextCompat;
import com.bomoko.mdk.fragments.ClearConfigDialogFragment;
import com.bomoko.mdk.activities.ConfigExportFileActivity;
import com.bomoko.mdk.activities.ConfigImportFileActivity;
import com.socks.ultrasshservice.config.Settings;
import androidx.appcompat.app.ActionBarDrawerToggle;
import android.os.PersistableBundle;
import android.content.res.Configuration;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatRadioButton;
import android.widget.RadioGroup;
import com.socks.ultrasshservice.config.ConfigParser;
import androidx.core.app.ActivityCompat;
import android.content.DialogInterface;
import com.socks.ultrasshservice.tunnel.TunnelManagerHelper;
import com.socks.ultrasshservice.LaunchVpn;
import com.bomoko.mdk.activities.AboutActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;
import com.bomoko.mdk.model.ViewFragment;
import android.text.InputType;
import android.widget.ImageButton;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import com.google.android.material.navigation.NavigationView;
import android.util.AttributeSet;
import com.bomoko.mdk.util.GoogleFeedbackUtils;
import com.bomoko.mdk.activities.BaseActivity;
import com.socks.ultrasshservice.tunnel.TunnelUtils;
import android.text.TextUtils;
import com.bomoko.mdk.preference.LocaleHelper;
import androidx.annotation.Nullable;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import com.bomoko.mdk.activities.ConfigGeralActivity;
import com.bomoko.mdk.activities.AboutActivity;
import com.bomoko.mdk.fragments.SSLDialogFragment;
import android.view.View.OnClickListener;
import com.bomoko.mdk.view.PayloadGenerator;

import android.net.TrafficStats;
import android.annotation.SuppressLint;
import com.socks.ultrasshservice.logger.ConnectionStatus;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import java.util.ArrayList;
import android.widget.AdapterView;
import com.socks.ultrasshservice.config.PasswordCache;
import io.github.yavski.fabspeeddial.FabSpeedDial;
import com.google.android.material.internal.NavigationMenu;

/**
 * Activity Principal
 * @author SlipkHunter
 */

public class SocksHttpMainActivity extends BaseActivity
	implements DrawerLayout.DrawerListener,
			View.OnClickListener, RadioGroup.OnCheckedChangeListener,
				CompoundButton.OnCheckedChangeListener, SkStatus.StateListener
{

	private static final int position = 0;

	private TextView status;

	private int loginVisibility;


	@Override
	public void updateState(final String state, String msg, int localizedResId, final ConnectionStatus level, Intent intent)
	{
		mHandler.post(new Runnable() {
				@Override
				public void run() {
					doUpdateLayout();
					if (SkStatus.isTunnelActive()){

						if (level.equals(ConnectionStatus.LEVEL_CONNECTED)){
							status.setText(R.string.connected);
						}

						if (level.equals(ConnectionStatus.LEVEL_NOTCONNECTED)){
							status.setText(R.string.servicestop);
						}	

						if (level.equals(ConnectionStatus.LEVEL_CONNECTING_SERVER_REPLIED)){
							status.setText(R.string.authenticating);
						}		

						if (level.equals(ConnectionStatus.LEVEL_CONNECTING_NO_SERVER_REPLY_YET)){
							status.setText(R.string.connecting);
						}			
						if (level.equals(ConnectionStatus.LEVEL_AUTH_FAILED)){
							status.setText(R.string.authfailed);
						}					
						if (level.equals(ConnectionStatus.UNKNOWN_LEVEL)){
							status.setText(R.string.disconnected);
						}				
						//if (level.equals(ConnectionStatus.LEVEL_RECONNECTING)){
						//		status.setText(R.string.reconnecting);
					}				
					if (level.equals(ConnectionStatus.LEVEL_NONETWORK)){
						status.setText(R.string.nonetwork);
					}			

				}
			});

		switch (state) {
			case SkStatus.SSH_CONECTADO:
				// carrega ads banner
				/*if (adsBannerView != null && TunnelUtils.isNetworkOnline(SocksHttpMainActivity.this)) {
					adsBannerView.setAdListener(new AdListener() {
							@Override
							public void onAdLoaded() {
								if (adsBannerView != null && !isFinishing()) {
									adsBannerView.setVisibility(View.VISIBLE);
								}
							}
						});
					adsBannerView.postDelayed(new Runnable() {
							@Override
							public void run() {
								// carrega ads interestitial
								AdsManager.newInstance(getApplicationContext())
									.loadAdsInterstitial();
								// ads banner
								if (adsBannerView != null && !isFinishing()) {
									adsBannerView.loadAd(new AdRequest.Builder()
														 .build());
								}
							}
						}, 5000);
				}*/
				break;
		}
	}

	private static final String TAG = SocksHttpMainActivity.class.getSimpleName();
	private static final String UPDATE_VIEWS = "MainUpdate";
	public static final String OPEN_LOGS = "com.bomoko.mdk:openLogs";
	
	private DrawerLog mDrawer;
	private DrawerPanelMain mDrawerPanel;
	
	private Settings mConfig;
	private Toolbar toolbar_main;
	private Handler mHandler;
	
	private LinearLayout mainLayout;
	private LinearLayout loginLayout;
	private LinearLayout proxyInputLayout;
	private TextView proxyText;
	private RadioGroup metodoConexaoRadio;
	private LinearLayout payloadLayout;
	private TextInputEditText payloadEdit;
	private SwitchCompat customPayloadSwitch;
	private Button starterButton;
	
	private ImageButton inputPwShowPass;
	private TextInputEditText inputPwUser;
	private TextInputEditText inputPwPass;
	
	private LinearLayout configMsgLayout;
	private TextView configMsgText;
    
    private LinearLayout sslInputLayout;
	private TextView sslText;
	private PayloadGenerator paygen;
	
	private Handler mHandler2 = new Handler();
	private long mStartRX = 0;
	private long mStartTX = 0;
	private final Runnable mRunnable = new Runnable() {
		public void run() {
			TextView RX = (TextView) findViewById(R.id.RX);
			TextView TX = (TextView) findViewById(R.id.TX);
			long resetdownload=TrafficStats.getTotalRxBytes();

			long rxBytes = TrafficStats.getTotalRxBytes() - mStartRX;

			RX.setText(Long.toString(rxBytes)+ " bytes");
			if (rxBytes >= 1024) {

				long rxKb = rxBytes / 1024;

				RX.setText(Long.toString(rxKb)+ " KB");
				if (rxKb >= 1024) {

					long rxMB = rxKb / 1024;

					RX.setText(Long.toString(rxMB)+ " MB");
					if (rxMB >= 1024) {

						long rxGB = rxMB / 1024;

						RX.setText(Long.toString(rxGB) + " GB");
					}
				}
			}

			mStartRX=resetdownload;

			long resetupload=TrafficStats.getTotalTxBytes();

			long txBytes = TrafficStats.getTotalTxBytes() - mStartTX;

			TX.setText(Long.toString(txBytes)+ " bytes");
			if (txBytes >= 1024) {

				long txKb = txBytes / 1024;

				TX.setText(Long.toString(txKb)+ " KB");
				if (txKb >= 1024) {

					long txMB = txKb / 1024;

					TX.setText(Long.toString(txMB)+ " MB");
					if (txMB >= 1024) {

						long txGB = txMB / 1024;

						TX.setText(Long.toString(txGB)+ " GB");
					}
				}
			}

			mStartTX=resetupload;

			mHandler2.postDelayed(mRunnable, 1000);
		}
	};


	@Override
    protected void onCreate(@Nullable Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

		mHandler = new Handler();
		mConfig = new Settings(this);
		mDrawer = new DrawerLog(this);
		mDrawerPanel = new DrawerPanelMain(this);
		
		SharedPreferences prefs = getSharedPreferences(SocksHttpApp.PREFS_GERAL, Context.MODE_PRIVATE);
		
		mStartRX = TrafficStats.getTotalRxBytes();
		mStartTX = TrafficStats.getTotalTxBytes();

		if (mStartRX == TrafficStats.UNSUPPORTED
			|| mStartTX == TrafficStats.UNSUPPORTED) {
			AlertDialog.Builder alert = new AlertDialog.Builder(this);
			alert.setTitle("Uh Oh!");
			alert.setMessage("Your device does not support traffic stat monitoring.");
			alert.show();

		} else {
			mHandler2.postDelayed(mRunnable, 1000);
		}
		
		boolean showFirstTime = prefs.getBoolean("connect_first_time", true);
		int lastVersion = prefs.getInt("last_version", 0);

		// se primeira vez
		if (showFirstTime)
        {
            SharedPreferences.Editor pEdit = prefs.edit();
            pEdit.putBoolean("connect_first_time", false);
            pEdit.apply();

			Settings.setDefaultConfig(this);

			showBoasVindas();
        }

		try {
			int idAtual = ConfigParser.getBuildId(this);

			if (lastVersion < idAtual) {
				SharedPreferences.Editor pEdit = prefs.edit();
				pEdit.putInt("last_version", idAtual);
				pEdit.apply();

				// se estiver atualizando
				if (!showFirstTime) {
					if (lastVersion <= 12) {
						Settings.setDefaultConfig(this);
						Settings.clearSettings(this);

						Toast.makeText(this, "Settings have been cleaned to avoid bugs",
							Toast.LENGTH_LONG).show();
					}
				}

			}
		} catch(IOException e) {}
		
		
		// set layout
		doLayout();

		// verifica se existe algum problema
		SkProtect.CharlieProtect();

		// recebe local dados
		IntentFilter filter = new IntentFilter();
		filter.addAction(UPDATE_VIEWS);
		filter.addAction(OPEN_LOGS);
		
		LocalBroadcastManager.getInstance(this)
			.registerReceiver(mActivityReceiver, filter);
			
		doUpdateLayout();
	}


	/**
	 * Layout
	 */
	 
	 
	 
	
	 
	 
	 
	private void doLayout() {
		setContentView(R.layout.activity_main_drawer);

		toolbar_main = (Toolbar) findViewById(R.id.toolbar_main);
		mDrawerPanel.setDrawer(toolbar_main);
		setSupportActionBar(toolbar_main);
		status= (TextView) findViewById(R.id.monsour_stats);

		mDrawer.setDrawer(this);
		
		
		FabSpeedDial fabSpeedDial = (FabSpeedDial)findViewById(R.id.fabSpeedDial);
        fabSpeedDial.setMenuListener(new FabSpeedDial.MenuListener() {

                @Override
                public boolean onPrepareMenu(NavigationMenu navigationMenu) {

                    return true;

                }

                @Override
                public boolean onMenuItemSelected(MenuItem menuItem)
                {

                    switch (menuItem.getItemId()) {
						case R.id.item1:
							String url = "https://speedtest.net/";
							Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
							intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
							startActivity(Intent.createChooser(intent, getText(R.string.open_with)));
							setTimeout(5000);
                            setInterval(5000);
							break;
							
						case R.id.login:
							askForPW(R.string.password);
						/*case R.id.configUpdate:
							updateConfig(false);*/
							break;
							
						case R.id.payloadGenerator:
							com.bomoko.mdk.tweak.TweakListDialog.show(SocksHttpMainActivity.this);
							break;

						case R.id.miSettings:
							Intent intentSettings = new Intent(SocksHttpMainActivity.this, ConfigGeralActivity.class);
							//intentSettings.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
							startActivity(intentSettings);
							break;
						case R.id.miLimparConfig:
							if (!SkStatus.isTunnelActive()) {
								DialogFragment dialog = new ClearConfigDialogFragment();
								dialog.show(getSupportFragmentManager(), "alertClearConf");

							}
							break;
						case R.id.miExit:
							showExitDialog();
							break;



					}
                    return true;
                }

				private void setInterval(int p0)
				{
					// TODO: Implement this method
				}

				private void setTimeout(int p0)
				{
					// TODO: Implement this method
				}

                @Override
                public void onMenuClosed() {

                }
			});
		
		mainLayout = (LinearLayout) findViewById(R.id.activity_mainLinearLayout);
		loginLayout = (LinearLayout) findViewById(R.id.activity_mainInputPasswordLayout);
		starterButton = (Button) findViewById(R.id.activity_starterButtonMain);

		inputPwUser = (TextInputEditText) findViewById(R.id.activity_mainInputPasswordUserEdit);
		inputPwPass = (TextInputEditText) findViewById(R.id.activity_mainInputPasswordPassEdit);

		inputPwShowPass = (ImageButton) findViewById(R.id.activity_mainInputShowPassImageButton);

		((TextView) findViewById(R.id.activity_mainAutorText))
			.setOnClickListener(this);

		proxyInputLayout = (LinearLayout) findViewById(R.id.activity_mainInputProxyLayout);
		proxyText = (TextView) findViewById(R.id.activity_mainProxyText);
        sslInputLayout = (LinearLayout) findViewById(R.id.activity_mainInputSSLLayout);
		sslText = (TextView) findViewById(R.id.activity_mainSSLText);
        sslText.setText(mConfig.getPrivString(Settings.CUSTOM_SNI));

		/*Spinner spinnerTunnelType = (Spinner) findViewById(R.id.activity_mainTunnelTypeSpinner);
		String[] items = new String[]{"SSH DIRECT", "SSH + PROXY", "SSH + SSL (beta)"};
		//create an adapter to describe how the items are displayed, adapters are used in several places in android.
		//There are multiple variations of this, but this is the basic variant.
		ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, items);
		//set the spinners adapter to the previously created one.
		spinnerTunnelType.setAdapter(adapter);*/
		
		metodoConexaoRadio = (RadioGroup) findViewById(R.id.activity_mainMetodoConexaoRadio);
		customPayloadSwitch = (SwitchCompat) findViewById(R.id.activity_mainCustomPayloadSwitch);

		starterButton.setOnClickListener(this);
		proxyInputLayout.setOnClickListener(this);
		sslInputLayout.setOnClickListener(this);
        
		payloadLayout = (LinearLayout) findViewById(R.id.activity_mainInputPayloadLinearLayout);
		payloadEdit = (TextInputEditText) findViewById(R.id.activity_mainInputPayloadEditText);

		configMsgLayout = (LinearLayout) findViewById(R.id.activity_mainMensagemConfigLinearLayout);
		configMsgText = (TextView) findViewById(R.id.activity_mainMensagemConfigTextView);
        
		// fix bugs
		if (mConfig.getPrefsPrivate().getBoolean(Settings.CONFIG_PROTEGER_KEY, false)) {
			if (mConfig.getPrefsPrivate().getBoolean(Settings.CONFIG_INPUT_PASSWORD_KEY, false)) {
				inputPwUser.setText(mConfig.getPrivString(Settings.USUARIO_KEY));
				inputPwPass.setText(mConfig.getPrivString(Settings.SENHA_KEY));
			}
		}
		else {
			payloadEdit.setText(mConfig.getPrivString(Settings.CUSTOM_PAYLOAD_KEY));
		}

		metodoConexaoRadio.setOnCheckedChangeListener(this);
		customPayloadSwitch.setOnCheckedChangeListener(this);

		// MDK : choix du protocole
		final android.widget.Spinner protoSpinner = (android.widget.Spinner) findViewById(R.id.activity_mainProtocolSpinner);
		final String[] protos = {"SSL > DIRECT", "SSL > PAYLOAD", "SSL > PROXY", "SSL > WS PROXY", "CUSTOM SNI"};
		android.widget.ArrayAdapter<String> protoAdapter = new android.widget.ArrayAdapter<String>(this, R.layout.spinner_item, protos);
		protoAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
		protoSpinner.setAdapter(protoAdapter);
		protoSpinner.setSelection(mConfig.getPrefsPrivate().getInt("mdkProtocol", 0), false);
		protoSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(android.widget.AdapterView<?> parent, View v, int pos, long id) {
				mConfig.getPrefsPrivate().edit().putInt("mdkProtocol", pos).apply();
				boolean proxy = (pos == 2 || pos == 3);
				boolean payload = (pos == 1 || pos == 3);
				metodoConexaoRadio.check(proxy ? R.id.activity_mainSSHProxyRadioButton : R.id.activity_mainSSHsslRadioButton);
				customPayloadSwitch.setChecked(payload);
			}
			@Override
			public void onNothingSelected(android.widget.AdapterView<?> parent) {}
		});
		protoSpinner.post(new Runnable() {
			@Override
			public void run() {
				protoSpinner.getOnItemSelectedListener().onItemSelected(null, null, protoSpinner.getSelectedItemPosition(), 0);
			}
		});
		inputPwShowPass.setOnClickListener(this);
		
		}
	
	
	
	
	
	private void doUpdateLayout() {
		SharedPreferences prefs = mConfig.getPrefsPrivate();

		boolean isRunning = SkStatus.isTunnelActive();
		int tunnelType = prefs.getInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_DIRECT);
		
		setStarterButton(starterButton, this);
		setPayloadSwitch(tunnelType, !prefs.getBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, true));

		String proxyStr = getText(R.string.no_value).toString();

		if (prefs.getBoolean(Settings.CONFIG_PROTEGER_KEY, false)) {
			loginVisibility = View.VISIBLE;
			proxyStr = "*******";
			proxyInputLayout.setEnabled(false);
			
			
			inputPwUser.setText(mConfig.getPrivString(Settings.USUARIO_KEY));
			inputPwPass.setText(mConfig.getPrivString(Settings.SENHA_KEY));

			inputPwUser.setEnabled(!isRunning);
			inputPwPass.setEnabled(!isRunning);
			inputPwShowPass.setEnabled(!isRunning);

			//inputPwPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
		}
		
		else {
			String proxy = mConfig.getPrivString(Settings.PROXY_IP_KEY);

			if (proxy != null && !proxy.isEmpty())
				proxyStr = String.format("%s:%s", proxy, mConfig.getPrivString(Settings.PROXY_PORTA_KEY));
			proxyInputLayout.setEnabled(!isRunning);
		} 

		proxyText.setText(proxyStr);
        String sniStr = getText(R.string.no_value).toString();
        
        if (prefs.getBoolean(Settings.CONFIG_PROTEGER_KEY, false)) {
            sniStr = "*******";
            sslInputLayout.setEnabled(false);
        }
        else {
            String sni = mConfig.getPrivString(Settings.CUSTOM_SNI);

            if (sni != null && !sni.isEmpty())
                sniStr = String.format(mConfig.getPrivString(Settings.CUSTOM_SNI));
            sslInputLayout.setEnabled(!isRunning);
        } 

		sslText.setText(sniStr);

		switch (tunnelType) {
			case Settings.bTUNNEL_TYPE_SSH_DIRECT:
				((AppCompatRadioButton) findViewById(R.id.activity_mainSSHDirectRadioButton))
					.setChecked(true);
				break;

			case Settings.bTUNNEL_TYPE_SSH_PROXY:
				((AppCompatRadioButton) findViewById(R.id.activity_mainSSHProxyRadioButton))
					.setChecked(true);
				break;
                
           case Settings.bTUNNEL_TYPE_SSH_SSLTUNNEL:
                ((AppCompatRadioButton) findViewById(R.id.activity_mainSSHsslRadioButton))
                    .setChecked(true);
				break;
		}
		
		
		
		
		
		
		
		
		

		int msgVisibility = View.GONE;
		int loginVisibility = View.GONE;
		String msgText = "";
		boolean enabled_radio = !isRunning;

		if (prefs.getBoolean(Settings.CONFIG_PROTEGER_KEY, false)) {
			
			if (prefs.getBoolean(Settings.CONFIG_INPUT_PASSWORD_KEY, false)) {
				loginVisibility = View.VISIBLE;
				
				inputPwUser.setText(mConfig.getPrivString(Settings.USUARIO_KEY));
				inputPwPass.setText(mConfig.getPrivString(Settings.SENHA_KEY));
				
				inputPwUser.setEnabled(!isRunning);
				inputPwPass.setEnabled(!isRunning);
				inputPwShowPass.setEnabled(!isRunning);
				
				//inputPwPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
			}
			
			String msg = mConfig.getPrivString(Settings.CONFIG_MENSAGEM_KEY);
			if (!msg.isEmpty()) {
				msgText = msg.replace("\n", "<br/>");
				msgVisibility = View.VISIBLE;
			}
			
			if (mConfig.getPrivString(Settings.PROXY_IP_KEY).isEmpty() ||
					mConfig.getPrivString(Settings.PROXY_PORTA_KEY).isEmpty()) {
				enabled_radio = false;
			}
		}

		loginLayout.setVisibility(loginVisibility);
		configMsgText.setText(msgText.isEmpty() ? "" : Html.fromHtml(msgText));
		configMsgLayout.setVisibility(msgVisibility);
		
		// desativa/ativa radio group
		for (int i = 0; i < metodoConexaoRadio.getChildCount(); i++) {
			metodoConexaoRadio.getChildAt(i).setEnabled(enabled_radio);
		}
	}
	
	
	private synchronized void doSaveData() {
		SharedPreferences prefs = mConfig.getPrefsPrivate();
		SharedPreferences.Editor edit = prefs.edit();

		if (mainLayout != null && !isFinishing())
			mainLayout.requestFocus();
		
		if (!prefs.getBoolean(Settings.CONFIG_PROTEGER_KEY, false)) {
			if (payloadEdit != null && !prefs.getBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, true)) {
				edit.putString(Settings.CUSTOM_PAYLOAD_KEY, payloadEdit.getText().toString());
			}
		}
		else {
			if (prefs.getBoolean(Settings.CONFIG_INPUT_PASSWORD_KEY, false)) {
				edit.putString(Settings.USUARIO_KEY, inputPwUser.getEditableText().toString());
				edit.putString(Settings.SENHA_KEY, inputPwPass.getEditableText().toString());
			}
		}

		edit.apply();
	}


	
	/**
	 * Tunnel SSH
	 */

	public void startOrStopTunnel(Activity activity) {
		if (SkStatus.isTunnelActive()) {
			com.bomoko.mdk.tweak.DnsttRunner.stop(activity);
			TunnelManagerHelper.stopSocksHttp(activity);
		}
		else {
			// oculta teclado se vísivel, tá com bug, tela verde
			//Utils.hideKeyboard(activity);
			
			Settings config = new Settings(activity);
			
			if (config.getPrefsPrivate()
					.getBoolean(Settings.CONFIG_INPUT_PASSWORD_KEY, false)) {
				if (inputPwUser.getText().toString().isEmpty() || 
						inputPwPass.getText().toString().isEmpty()) {
					Toast.makeText(this, R.string.error_userpass_empty, Toast.LENGTH_SHORT)
						.show();
					return;
				}
			}
			
			String dnsErr = com.bomoko.mdk.tweak.DnsttRunner.startIfNeeded(activity);
			if (dnsErr != null) {
				Toast.makeText(this, dnsErr, Toast.LENGTH_LONG).show();
				return;
			}
			
			Intent intent = new Intent(activity, LaunchVpn.class);
			intent.setAction(Intent.ACTION_MAIN);
			
			if (config.getHideLog()) {
				intent.putExtra(LaunchVpn.EXTRA_HIDELOG, true);
			}
			
			activity.startActivity(intent);
		}
	}

	private void setPayloadSwitch(int tunnelType, boolean isCustomPayload) {
		SharedPreferences prefs = mConfig.getPrefsPrivate();

		boolean isRunning = SkStatus.isTunnelActive();

		customPayloadSwitch.setChecked(isCustomPayload);

		if (prefs.getBoolean(Settings.CONFIG_PROTEGER_KEY, false)) {
			payloadEdit.setEnabled(false);
			
			if (mConfig.getPrivString(Settings.CUSTOM_PAYLOAD_KEY).isEmpty()) {
				customPayloadSwitch.setEnabled(false);
			}
			else {
				customPayloadSwitch.setEnabled(!isRunning);
			}
			
			if (!isCustomPayload && tunnelType == Settings.bTUNNEL_TYPE_SSH_PROXY)
				payloadEdit.setText(Settings.PAYLOAD_DEFAULT);
			else
				payloadEdit.setText("*******");
		}
		else {
			customPayloadSwitch.setEnabled(!isRunning);

			if (isCustomPayload) {
				payloadEdit.setText(mConfig.getPrivString(Settings.CUSTOM_PAYLOAD_KEY));
				payloadEdit.setEnabled(!isRunning);
				
				
			}
			else if (tunnelType == Settings.bTUNNEL_TYPE_SSH_PROXY) {
				payloadEdit.setText(Settings.PAYLOAD_DEFAULT);
				payloadEdit.setEnabled(false);
			}
		}
		
		////////

		if (isCustomPayload || tunnelType == Settings.bTUNNEL_TYPE_SSH_PROXY) {
			payloadLayout.setVisibility(View.VISIBLE);
			
			
			
		}
		else {
			payloadLayout.setVisibility(View.GONE);
		}

	}
	
	
	

	public void setStarterButton(Button starterButton, Activity activity) {
		String state = SkStatus.getLastState();
		boolean isRunning = SkStatus.isTunnelActive();

		if (starterButton != null) {
			int resId;
			
			SharedPreferences prefsPrivate = new Settings(activity).getPrefsPrivate();

			if (ConfigParser.isValidadeExpirou(prefsPrivate
					.getLong(Settings.CONFIG_VALIDADE_KEY, 0))) {
				resId = R.string.expired;
				starterButton.setEnabled(false);

				if (isRunning) {
					startOrStopTunnel(activity);
				}
			}
			else if (prefsPrivate.getBoolean(Settings.BLOQUEAR_ROOT_KEY, false) &&
					ConfigParser.isDeviceRooted(activity)) {
			   resId = R.string.blocked;
			   starterButton.setEnabled(false);
			   
			   Toast.makeText(activity, R.string.error_root_detected, Toast.LENGTH_SHORT)
					.show();

			   if (isRunning) {
				   startOrStopTunnel(activity);
			   }
			}
			else if (SkStatus.SSH_INICIANDO.equals(state)) {
				resId = R.string.stop;
				starterButton.setEnabled(false);
			}
			else if (SkStatus.SSH_PARANDO.equals(state)) {
				resId = R.string.state_stopping;
				starterButton.setEnabled(false);
			}
			else {
				resId = isRunning ? R.string.stop : R.string.start;
				starterButton.setEnabled(true);
			}

			starterButton.setText(resId);
		}
	}
	

	
	@Override
    public void onPostCreate(Bundle savedInstanceState, PersistableBundle persistentState) {
        super.onPostCreate(savedInstanceState, persistentState);
        if (mDrawerPanel.getToogle() != null)
			mDrawerPanel.getToogle().syncState();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (mDrawerPanel.getToogle() != null)
			mDrawerPanel.getToogle().onConfigurationChanged(newConfig);
    }
	
	private boolean isMostrarSenha = false;
	
	@Override
	public void onClick(View p1)
	{
		SharedPreferences prefs = mConfig.getPrefsPrivate();

		switch (p1.getId()) {
			case R.id.activity_starterButtonMain:
				doSaveData();
				startOrStopTunnel(this);
				break;

			case R.id.activity_mainInputProxyLayout:
				if (!prefs.getBoolean(Settings.CONFIG_PROTEGER_KEY, false)) {
					doSaveData();

					DialogFragment fragProxy = new ProxyRemoteDialogFragment();
					fragProxy.show(getSupportFragmentManager(), "proxyDialog");
				}
				break;
			
			case R.id.activity_mainInputSSLLayout:
				if (!prefs.getBoolean(Settings.CONFIG_PROTEGER_KEY, false)) {
					doSaveData();

					DialogFragment fragsni = new SSLDialogFragment();
					fragsni.show(getSupportFragmentManager(), "sslDialog");
				}
				break;

			case R.id.activity_mainAutorText:
				break;
				
			case R.id.activity_mainInputShowPassImageButton:
				isMostrarSenha = !isMostrarSenha;
				if (isMostrarSenha) {
					inputPwPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
					inputPwShowPass.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_visibility_black_24dp));
				}
				else {
					inputPwPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
					inputPwShowPass.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_visibility_off_black_24dp));
				}
			break;
		}
	}

	@Override
	public void onCheckedChanged(RadioGroup p1, int p2)
	{
		SharedPreferences.Editor edit = mConfig.getPrefsPrivate().edit();

		switch (p1.getCheckedRadioButtonId()) {
			case R.id.activity_mainSSHDirectRadioButton:
				edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_DIRECT);
				proxyInputLayout.setVisibility(View.GONE);
                sslInputLayout.setVisibility(View.GONE);
				break;

			case R.id.activity_mainSSHProxyRadioButton:
				edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_PROXY);
				proxyInputLayout.setVisibility(View.VISIBLE);
                sslInputLayout.setVisibility(View.GONE);
				break;
                
            case R.id.activity_mainSSHsslRadioButton:
                edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_SSLTUNNEL);
                proxyInputLayout.setVisibility(View.GONE);
                sslInputLayout.setVisibility(View.VISIBLE);
				break;
		}

		edit.apply();

		doSaveData();
		doUpdateLayout();
	}

	@Override
	public void onCheckedChanged(CompoundButton p1, boolean p2)
	{
		SharedPreferences prefs = mConfig.getPrefsPrivate();
		SharedPreferences.Editor edit = prefs.edit();

		switch (p1.getId()) {
			case R.id.activity_mainCustomPayloadSwitch:
				edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, !p2);
				setPayloadSwitch(prefs.getInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_DIRECT), p2);
				break;
		}

		edit.apply();

		doSaveData();
	}
	
	protected void showBoasVindas() {
		new AlertDialog.Builder(this)
            . setTitle(R.string.attention)
            . setMessage(R.string.first_start_msg)
			. setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface di, int p) {
					// ok
				}
			})
			. setCancelable(false)
            . show();
	}


	/**
	 * Recebe locais Broadcast
	 */

	private BroadcastReceiver mActivityReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action == null)
                return;

            if (action.equals(UPDATE_VIEWS) && !isFinishing()) {
				doUpdateLayout();
			}
			else if (action.equals(OPEN_LOGS)) {
				if (mDrawer != null && !isFinishing()) {
					DrawerLayout drawerLayout = mDrawer.getDrawerLayout();
					
					if (!drawerLayout.isDrawerOpen(GravityCompat.END)) {
						drawerLayout.openDrawer(GravityCompat.END);
					}
				}
			}
        }
    };


	@Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		if (mDrawerPanel.getToogle() != null && mDrawerPanel.getToogle().onOptionsItemSelected(item)) {
            return true;
        }

		// Menu Itens
		switch (item.getItemId()) {

			case R.id.miLimparConfig:
				if (!SkStatus.isTunnelActive()) {
					DialogFragment dialog = new ClearConfigDialogFragment();
					dialog.show(getSupportFragmentManager(), "alertClearConf");
				} else {
					Toast.makeText(this, R.string.error_tunnel_service_execution, Toast.LENGTH_SHORT)
						.show();
				}
				break;
				
			/*case R.id.login:
					askForPW(R.string.password);
				
                 break;*/
			case R.id.miSettings:
				Intent intentSettings = new Intent(this, ConfigGeralActivity.class);
				//intentSettings.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				startActivity(intentSettings);
				break;

			case R.id.miSettingImportar:
				if (SkStatus.isTunnelActive()) {
					Toast.makeText(this, R.string.error_tunnel_service_execution,
						Toast.LENGTH_SHORT).show();
				}
				else {
					Intent intentImport = new Intent(this, ConfigImportFileActivity.class);
					startActivity(intentImport);
				}
				break;

			case R.id.miSettingExportar:
				SharedPreferences prefs = mConfig.getPrefsPrivate();
				
				if (SkStatus.isTunnelActive()) {
					Toast.makeText(this, R.string.error_tunnel_service_execution,
						Toast.LENGTH_SHORT).show();
				}
				else if (prefs.getBoolean(Settings.CONFIG_PROTEGER_KEY, false)) {
					Toast.makeText(this, R.string.error_settings_blocked,
						Toast.LENGTH_SHORT).show();
				}
				else {
					Intent intentExport = new Intent(this, ConfigExportFileActivity.class);
					startActivity(intentExport);
				}
				break;

				// logs opções
			case R.id.miLimparLogs:
				mDrawer.clearLogs();
			break;
			
			case R.id.miExit:
				if (Build.VERSION.SDK_INT >= 16) {
					finishAffinity();
				}
				
				System.exit(0);
			break;
		}

		return super.onOptionsItemSelected(item);
	}


	private void askForPW(final int type) {
		AlertDialog.Builder dialog = new AlertDialog.Builder(this);
		//dialog.setTitle(R.string.title_auth);
		//  dialog.setMessage(R.string.auth_message);
		//dialog.setOnCancelListener();

		@SuppressLint("InflateParams")
			final View userpwlayout = getLayoutInflater()
			.inflate(R.layout.userpass, null, false);

		((EditText) userpwlayout.findViewById(R.id.username)).setText(mConfig.getPrivString(Settings.USUARIO_KEY));
		((EditText) userpwlayout.findViewById(R.id.password)).setText(mConfig.getPrivString(Settings.SENHA_KEY));
		((CheckBox) userpwlayout.findViewById(R.id.save_password)).setChecked(true);
		((ImageButton) userpwlayout.findViewById(R.id.show_password)).setOnClickListener(new View.OnClickListener() {

				@Override
				public void onClick(View v) {
					isMostrarSenha = !isMostrarSenha;
					if (isMostrarSenha) {
						((EditText) userpwlayout.findViewById(R.id.password)).setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
						((ImageButton) userpwlayout.findViewById(R.id.show_password)).setImageDrawable(ContextCompat.getDrawable(SocksHttpMainActivity.this, R.drawable.ic_visibility_off_black_24dp));
					}
					else {
						((EditText) userpwlayout.findViewById(R.id.password)).setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
						((ImageButton) userpwlayout.findViewById(R.id.show_password)).setImageDrawable(ContextCompat.getDrawable(SocksHttpMainActivity.this, R.drawable.ic_visibility_black_24dp));
					}
				}
			});
		dialog.setView(userpwlayout);



		dialog.setPositiveButton(android.R.string.ok,

			new DialogInterface.OnClickListener() {
//DialogInterface
				private static final int START_VPN_PROFILE = 0;

				private String mTransientAuthPW;
				@Override
				public void onClick(DialogInterface dialog, int which) {

					if (type == R.string.password) {
						SharedPreferences.Editor edit = mConfig.getPrefsPrivate().edit();

						String mUsername = ((EditText) userpwlayout.findViewById(R.id.username)).getText().toString();

						edit.putString(Settings.USUARIO_KEY, mUsername);

						String pw = ((EditText) userpwlayout.findViewById(R.id.password)).getText().toString();
						if (((CheckBox) userpwlayout.findViewById(R.id.save_password)).isChecked()) {
							edit.putString(Settings.SENHA_KEY, pw);
						} else {
							edit.remove(Settings.SENHA_KEY);
							mTransientAuthPW = pw;
						}

						edit.apply();
					}

					if (mTransientAuthPW != null)
						PasswordCache.setCachedPassword(null, PasswordCache.AUTHPASSWORD, mTransientAuthPW);
					onActivityResult(START_VPN_PROFILE, Activity.RESULT_OK, null);
				}

			});
		dialog.setNegativeButton(android.R.string.cancel,
			new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int which) {
					SkStatus.updateStateString("USER_VPN_PASSWORD_CANCELLED", "", R.string.state_user_vpn_password_cancelled,
											   ConnectionStatus.LEVEL_NOTCONNECTED);
					//finish();
				}
			});

		dialog.create().show();
	}

	@Override
	public void onBackPressed() {
		DrawerLayout layout = mDrawer.getDrawerLayout();

		if (mDrawerPanel.getDrawerLayout().isDrawerOpen(GravityCompat.START)) {
            mDrawerPanel.getDrawerLayout().closeDrawers();
        }
		else if (layout.isDrawerOpen(GravityCompat.END)) {
            // fecha drawer
			layout.closeDrawers();
        }
		else {
			// mostra opção para sair
			showExitDialog();
		}
	}

    @Override
    public void onResume() {
        super.onResume();
		com.bomoko.mdk.util.UpdateChecker.start(this);
		SkStatus.addStateListener(this);
		
    }

	@Override
	protected void onPause()
	{
		super.onPause();
		com.bomoko.mdk.util.UpdateChecker.stop();
		
		doSaveData();
		
		SkStatus.removeStateListener(this);
		
	}

	@Override
	protected void onDestroy()
	{
		super.onDestroy();
		
		mDrawer.onDestroy();

		LocalBroadcastManager.getInstance(this)
			.unregisterReceiver(mActivityReceiver);
			
	}
    
	

	
    
    /**
    * Navigation menu
    **/
    
    public class DrawerPanelMain
    implements NavigationView.OnNavigationItemSelectedListener
    {
        private AppCompatActivity mActivity;

        public DrawerPanelMain(AppCompatActivity activity) {
            mActivity = activity;
        }


        private DrawerLayout drawerLayout;
        private ActionBarDrawerToggle toggle;

        public void setDrawer(Toolbar toolbar) {
            NavigationView drawerNavigationView = (NavigationView) mActivity.findViewById(R.id.drawerNavigationView);
            drawerLayout = (DrawerLayout) mActivity.findViewById(R.id.drawerLayoutMain);

            // set drawer
            toggle = new ActionBarDrawerToggle(mActivity,
                                               drawerLayout, toolbar, R.string.open, R.string.cancel);

            drawerLayout.setDrawerListener(toggle);

            toggle.syncState();

            // set app info
            PackageInfo pinfo = Utils.getAppInfo(mActivity);
            if (pinfo != null) {
                String version_nome = pinfo.versionName;
                int version_code = pinfo.versionCode;
                String header_text = String.format("v. %s (%d)", version_nome, version_code);

                View view = drawerNavigationView.getHeaderView(0);

                TextView app_info_text = view.findViewById(R.id.nav_headerAppVersion);
                app_info_text.setText(header_text);
            }

            // set navigation view
            drawerNavigationView.setNavigationItemSelectedListener(this);
        }

        public ActionBarDrawerToggle getToogle() {
            return toggle;
        }

        public DrawerLayout getDrawerLayout() {
            return drawerLayout;
        }

        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem item) {
            int id = item.getItemId();

            switch(id)
            {
               /* case R.id.payloadGenerator:
                    showPayloadGenerator();
					break;*/
                    
                case R.id.miPhoneConfg:
                    PackageInfo app_info = Utils.getAppInfo(mActivity);
                    if (app_info != null) {
                        String aparelho_marca = Build.BRAND.toUpperCase();

                        if (aparelho_marca.equals("SAMSUNG") || aparelho_marca.equals("HUAWEY")) {
                            Toast.makeText(mActivity, R.string.error_no_supported, Toast.LENGTH_SHORT)
                                .show();
                        }
                        else {
                            try {
                                Intent in = new Intent(Intent.ACTION_MAIN);
                                in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                in.setClassName("com.android.settings", "com.android.settings.RadioInfo");
                                mActivity.startActivity(in);
                            } catch(Exception e) {
                                Toast.makeText(mActivity, R.string.error_no_supported, Toast.LENGTH_SHORT)
                                    .show();
                            }
                        }
                    }
                    break;

                case R.id.miSettings:
                    Intent intent = new Intent(mActivity, ConfigGeralActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    mActivity.startActivity(intent);
                    break;

                case R.id.miSettingsSSH:
                    Intent intent2 = new Intent(mActivity, ConfigGeralActivity.class);
                    intent2.setAction(ConfigGeralActivity.OPEN_SETTINGS_SSH);
                    intent2.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    mActivity.startActivity(intent2);
                    break;

                /*case R.id.miAvaliarPlaystore:
                    String url = "https://play.google.com/store/apps/details?id=com.bomoko.mdk";
                    Intent intent3 = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    intent3.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    mActivity.startActivity(Intent.createChooser(intent3, mActivity.getText(R.string.open_with)));
                    break;

                case R.id.miSendFeedback:
                    if (false && Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH) {
                        try {
                            GoogleFeedbackUtils.bindFeedback(mActivity);
                        } catch (Exception e) {
                            Toast.makeText(mActivity, "Not available on your device", Toast.LENGTH_SHORT)
                                .show();
                            SkStatus.logDebug("Error: " + e.getMessage());
                        }
                    }
                    else {
                        Intent email = new Intent(Intent.ACTION_SEND);  
                        email.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                        email.putExtra(Intent.EXTRA_EMAIL, new String[]{});  
                        email.putExtra(Intent.EXTRA_SUBJECT, "MDK - " + mActivity.getString(R.string.feedback));  
                        //email.putExtra(Intent.EXTRA_TEXT, "");  

                        //need this to prompts email client only  
                        email.setType("message/rfc822");  

                        mActivity.startActivity(Intent.createChooser(email, "Choose an Email client:"));
                    }
                    break;*/

                case R.id.miAbout:
                    if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                        drawerLayout.closeDrawers();
                    }
                    Intent aboutIntent = new Intent(mActivity, AboutActivity.class);
                    mActivity.startActivity(aboutIntent);
                    break;
            }

            return true;
        }

    }
    
    /** set payload generator**/
    private void showPayloadGenerator() {
		PayloadGenerator payloadGenerator = new PayloadGenerator(this);
		payloadGenerator.setDialogTitle("Payload Generator");
		payloadGenerator.setGenerateListener("Save", new PayloadGenerator.OnGenerateListener() {
				@Override
				public void onGenerate(String payloadGenerated) {
					payloadEdit.setText(payloadGenerated);
				}
			});
		payloadGenerator.show();
	}


	/**
	 * DrawerLayout Listener
	 */

	@Override
	public void onDrawerOpened(View view) {
		if (view.getId() == R.id.activity_mainLogsDrawerLinear) {
			toolbar_main.getMenu().clear();
			getMenuInflater().inflate(R.menu.logs_menu, toolbar_main.getMenu());
		}
	}

	@Override
	public void onDrawerClosed(View view) {
		if (view.getId() == R.id.activity_mainLogsDrawerLinear) {
			toolbar_main.getMenu().clear();
			getMenuInflater().inflate(R.menu.main_menu, toolbar_main.getMenu());
		}
	}

	@Override
	public void onDrawerStateChanged(int stateId) {}
	@Override
	public void onDrawerSlide(View view, float p2) {}

	
	/**
	 * Utils
	 */

	public static void updateMainViews(Context context) {
		Intent updateView = new Intent(UPDATE_VIEWS);
		LocalBroadcastManager.getInstance(context)
			.sendBroadcast(updateView);
	}
	
	public void showExitDialog() {
		AlertDialog dialog = new AlertDialog.Builder(this).
			create();
		dialog.setTitle(getString(R.string.attention));
		dialog.setMessage(getString(R.string.alert_exit));

		dialog.setButton(DialogInterface.BUTTON_POSITIVE, getString(R.
				string.exit),
			new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int which)
				{
					Utils.exitAll(SocksHttpMainActivity.this);
				}
			}
		);

		dialog.setButton(DialogInterface.BUTTON_NEGATIVE, getString(R.
				string.minimize),
			new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int which) {
					// minimiza app
					Intent startMain = new Intent(Intent.ACTION_MAIN);
					startMain.addCategory(Intent.CATEGORY_HOME);
					startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
					startActivity(startMain);
				}
			}
		);

		dialog.show();
	}
}


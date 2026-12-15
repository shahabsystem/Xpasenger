package cl.coders.faketraveler;

import static cl.coders.faketraveler.MainActivity.DECIMAL_FORMAT;
import static cl.coders.faketraveler.MainActivity.sharedPrefKey;
import static cl.coders.faketraveler.SharedPrefsUtil.getDouble;
import static cl.coders.faketraveler.SharedPrefsUtil.putDouble;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import com.google.android.material.card.MaterialCardView;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import android.content.SharedPreferences;
import android.os.PowerManager;
import android.provider.Settings;
import android.app.AlertDialog;
import android.widget.Toast;
import com.google.android.material.button.MaterialButtonToggleGroup;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MoreActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_more);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.more_layout), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        Context context = getApplicationContext();
        loadRemoteBanner();
        SharedPreferences sharedPref = context.getSharedPreferences(sharedPrefKey, Context.MODE_PRIVATE);

        TextView tvLeafletLicense = findViewById(R.id.tv_LeafletLicense);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            tvLeafletLicense.setText(Html.fromHtml(getString(R.string.ActivityMore_LeafletLicense),
                    Html.FROM_HTML_MODE_LEGACY));
        } else {
            tvLeafletLicense.setText(Html.fromHtml(getString(R.string.ActivityMore_LeafletLicense)));
        }
        tvLeafletLicense.setMovementMethod(LinkMovementMethod.getInstance());

        EditText etDMockLat = findViewById(R.id.et_DMockLat);
        etDMockLat.setText(DECIMAL_FORMAT.format(getDouble(sharedPref, "dLat", 0)));
        etDMockLat.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                Context context = getApplicationContext();
                SharedPreferences sharedPref = context.getSharedPreferences(sharedPrefKey, Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPref.edit();

                if (etDMockLat.getText().toString().isBlank()) {
                    putDouble(editor, "dLat", 0);
                } else {
                    try {
                        putDouble(editor, "dLat", Double.parseDouble(etDMockLat.getText().toString()));
                    } catch (Throwable t) {
                        Log.e(MoreActivity.class.toString(), "Could not parse dLat!", t);
                    }
                }

                editor.apply();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
            }
        });

        EditText etDMockLon = findViewById(R.id.et_DMockLon);
        etDMockLon.setText(DECIMAL_FORMAT.format(getDouble(sharedPref, "dLng", 0)));
        etDMockLon.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                Context context = getApplicationContext();
                SharedPreferences sharedPref = context.getSharedPreferences(sharedPrefKey, Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPref.edit();

                if (etDMockLon.getText().toString().isBlank()) {
                    putDouble(editor, "dLng", 0);
                } else {
                    try {
                        putDouble(editor, "dLng", Double.parseDouble(etDMockLon.getText().toString()));
                    } catch (Throwable t) {
                        Log.e(MoreActivity.class.toString(), "Could not parse dLng!", t);
                    }
                }

                editor.apply();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
            }
        });

        EditText etMockCount = findViewById(R.id.et_MockCount);
        etMockCount.setText(String.format(Locale.ROOT, "%d", sharedPref.getInt("mockCount", 0)));
        etMockCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                Context context = getApplicationContext();
                SharedPreferences sharedPref = context.getSharedPreferences(sharedPrefKey, Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPref.edit();

                if (etMockCount.getText().toString().isBlank()) {
                    editor.putInt("mockCount", 0);
                } else {
                    try {
                        editor.putInt("mockCount", Integer.parseInt(etMockCount.getText().toString()));
                    } catch (Throwable t) {
                        Log.e(MoreActivity.class.toString(), "Could not parse mockCount!", t);
                    }
                }

                editor.apply();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
            }
        });

        EditText etMockFrequency = findViewById(R.id.et_MockFrequency);
        etMockFrequency.setText(String.format(Locale.ROOT, "%d", sharedPref.getInt("mockFrequency", 10)));
        etMockFrequency.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                Context context = getApplicationContext();
                SharedPreferences sharedPref = context.getSharedPreferences(sharedPrefKey, Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPref.edit();

                if (etMockFrequency.getText().toString().isBlank()) {
                    editor.putInt("mockFrequency", 10);
                } else {
                    try {
                        editor.putInt("mockFrequency", Integer.parseInt(etMockFrequency.getText().toString()));
                    } catch (Throwable t) {
                        Log.e(MoreActivity.class.toString(), "Could not parse mockFrequency!", t);
                    }
                }

                editor.apply();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });

        MaterialButtonToggleGroup movementMode = findViewById(R.id.tg_movement_mode);
        String savedMode = sharedPref.getString("movementMode",
                sharedPref.getBoolean("mockSpeed", true) ? "vehicle" : "walk");
        movementMode.check("walk".equals(savedMode) ? R.id.btn_movement_walk : R.id.btn_movement_vehicle);
        movementMode.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            boolean vehicleMode = checkedId == R.id.btn_movement_vehicle;
            sharedPref.edit()
                    .putString("movementMode", vehicleMode ? "vehicle" : "walk")
                    .putBoolean("mockSpeed", true)
                    .apply();
        });


        EditText etMapProvider = findViewById(R.id.et_MapProvider);
        etMapProvider.setText(sharedPref.getString("mapProvider",
                MapProviderUtil.getDefaultMapProvider(Locale.getDefault())));
        etMapProvider.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                Context context = getApplicationContext();
                SharedPreferences sharedPref = context.getSharedPreferences(sharedPrefKey, Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPref.edit();

                if (etMapProvider.getText().toString().isBlank()) {
                    editor.putString("mapProvider", MapProviderUtil.getDefaultMapProvider(Locale.getDefault()));
                } else {
                    editor.putString("mapProvider", etMapProvider.getText().toString());
                }

                editor.apply();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });
    }


    public void openBatterySettings(View view) {
        try {
            PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && powerManager != null
                    && !powerManager.isIgnoringBatteryOptimizations(getPackageName())) {
                Intent request = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:" + getPackageName()));
                startActivity(request);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            } else {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        } catch (Exception e) {
            try { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            catch (Exception ignored) { Toast.makeText(this, "بازکردن تنظیمات باتری ممکن نیست.", Toast.LENGTH_LONG).show(); }
        }
    }

    public void openMockLocationSettings(View view) {
        try {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
        } catch (Exception e) {
            openExternal("https://developer.android.com/studio/debug/dev-options?hl=en-419");
        }
    }

    public void showKeepAliveHelp(View view) {
        new AlertDialog.Builder(this)
                .setTitle("جلوگیری از توقف برنامه")
                .setMessage("۱) محدودیت باتری برنامه را غیرفعال کنید.\n۲) در گوشی‌های دارای مدیریت خودکار، برنامه را در فهرست برنامه‌های محافظت‌شده یا اجرای خودکار مجاز کنید.\n۳) برنامه را از فهرست برنامه‌های اخیر قفل کنید، اگر گوشی چنین قابلیتی دارد.\n۴) از زدن «توقف اجباری» خودداری کنید؛ پس از توقف اجباری، اندروید اجرای خودکار برنامه را مسدود می‌کند و باید آن را دستی باز کنید.\n\nبرای تنظیم Mock Location نیز برنامه را در گزینه‌های توسعه‌دهنده انتخاب کنید.")
                .setPositiveButton("تنظیمات باتری", (dialog, which) -> openBatterySettings(null))
                .setNegativeButton("متوجه شدم", null)
                .show();
    }

    public void showForceStopHelp(View view) {
        new AlertDialog.Builder(this)
                .setTitle("راه‌اندازی دوباره پس از توقف اجباری")
                .setMessage("اندروید پس از انتخاب «توقف اجباری»، اجرای خودکار برنامه و سرویس‌های آن را مسدود می‌کند. هیچ برنامه‌ای نمی‌تواند این محدودیت سیستمی را دور بزند. برای ادامهٔ کار، برنامه را یک‌بار به‌صورت دستی از صفحهٔ اصلی گوشی باز کنید و دوباره موقعیت را اعمال کنید. برای کاهش احتمال توقف ناخواسته، محدودیت باتری را غیرفعال و اجرای پس‌زمینه را در تنظیمات سازندهٔ گوشی مجاز کنید.")
                .setPositiveButton("بازکردن تنظیمات باتری", (dialog, which) -> openBatterySettings(null))
                .setNegativeButton("بستن", null)
                .show();
    }

    public void openCoffeeLink(View view) {
        openExternal("https://coffeebede.com/shahabsystem");
    }

    public void openDonationLink(View view) {
        openExternal("https://reymit.ir/shahabsystem");
    }

    private void openExternal(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Log.w(MoreActivity.class.toString(), "No application can open link", e);
        }
    }

    /**
     * The ad is opt-in remotely. Any network, parsing, or WebView failure leaves
     * the container hidden, so the settings screen remains usable offline.
     */
    private void loadRemoteBanner() {
        Thread thread = new Thread(() -> {
            HttpURLConnection configConnection = null;
            HttpURLConnection bannerConnection = null;
            try {
                URL configUrl = new URL("https://raw.githubusercontent.com/shahabsystem/timegoo/main/timegoo-config.json");
                configConnection = (HttpURLConnection) configUrl.openConnection();
                configConnection.setConnectTimeout(4500);
                configConnection.setReadTimeout(4500);
                configConnection.setRequestMethod("GET");
                configConnection.setUseCaches(false);
                JSONObject config = new JSONObject(readFully(configConnection.getInputStream()));
                if (!config.optBoolean("banner_enabled", false)) return;

                String bannerUrl = config.optString("banner_html_url",
                        "https://raw.githubusercontent.com/shahabsystem/timegoo/main/banner.html");
                bannerConnection = (HttpURLConnection) new URL(bannerUrl).openConnection();
                bannerConnection.setConnectTimeout(4500);
                bannerConnection.setReadTimeout(4500);
                bannerConnection.setRequestMethod("GET");
                bannerConnection.setUseCaches(false);
                String html = readFully(bannerConnection.getInputStream());

                runOnUiThread(() -> {
                    MaterialCardView container = findViewById(R.id.ad_container);
                    WebView banner = findViewById(R.id.ad_webview);
                    try {
                        WebSettings settings = banner.getSettings();
                        settings.setJavaScriptEnabled(false);
                        settings.setDomStorageEnabled(false);
                        settings.setAllowFileAccess(false);
                        settings.setAllowContentAccess(false);
                        banner.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                        banner.setVerticalScrollBarEnabled(false);
                        banner.setHorizontalScrollBarEnabled(false);
                        banner.loadDataWithBaseURL(bannerUrl,
                                html, "text/html", "UTF-8", null);
                        container.setVisibility(View.VISIBLE);
                    } catch (Exception e) {
                        container.setVisibility(View.GONE);
                        Log.w(MoreActivity.class.toString(), "Could not render remote banner", e);
                    }
                });
            } catch (Exception e) {
                Log.i(MoreActivity.class.toString(), "Remote banner unavailable; keeping it hidden.", e);
                runOnUiThread(() -> {
                    View container = findViewById(R.id.ad_container);
                    if (container != null) container.setVisibility(View.GONE);
                });
            } finally {
                if (configConnection != null) configConnection.disconnect();
                if (bannerConnection != null) bannerConnection.disconnect();
            }
        });
        thread.setName("remote-banner-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private String readFully(InputStream input) throws Exception {
        try (InputStream in = input; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }
}

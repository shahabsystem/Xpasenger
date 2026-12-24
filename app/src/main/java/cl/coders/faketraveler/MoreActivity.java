package cl.coders.faketraveler;

import static cl.coders.faketraveler.MainActivity.DECIMAL_FORMAT;
import static cl.coders.faketraveler.MainActivity.sharedPrefKey;
import static cl.coders.faketraveler.SharedPrefsUtil.getDouble;
import static cl.coders.faketraveler.SharedPrefsUtil.putDouble;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.net.Uri;
import android.os.PowerManager;
import android.provider.Settings;
import android.app.AlertDialog;
import android.widget.Toast;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebSettings;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Spinner;
import android.widget.AdapterView;

import com.google.android.material.materialswitch.MaterialSwitch;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MoreActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeUtil.applySavedTheme(this);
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

        RemoteBannerLoader.load(this, findViewById(R.id.remote_banner), findViewById(R.id.remote_banner_title));
        Context context = getApplicationContext();
        SharedPreferences sharedPref = context.getSharedPreferences(sharedPrefKey, Context.MODE_PRIVATE);

        RadioGroup themeGroup = findViewById(R.id.rg_theme_mode);
        String savedTheme = sharedPref.getString("themeMode", ThemeUtil.SYSTEM);
        if (ThemeUtil.DARK.equals(savedTheme)) themeGroup.check(R.id.rb_theme_dark);
        else if (ThemeUtil.LIGHT.equals(savedTheme)) themeGroup.check(R.id.rb_theme_light);
        else themeGroup.check(R.id.rb_theme_system);
        themeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_theme_dark) ThemeUtil.saveAndApply(this, ThemeUtil.DARK);
            else if (checkedId == R.id.rb_theme_light) ThemeUtil.saveAndApply(this, ThemeUtil.LIGHT);
            else ThemeUtil.saveAndApply(this, ThemeUtil.SYSTEM);
        });



        MaterialSwitch autoStartSwitch = findViewById(R.id.switch_auto_start);
        autoStartSwitch.setChecked(sharedPref.getBoolean("autoStartApproved", false));
        autoStartSwitch.setOnCheckedChangeListener((button, isChecked) -> {
            if (!isChecked) {
                sharedPref.edit().putBoolean("autoStartApproved", false).apply();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle(R.string.autostart_consent_title)
                    .setMessage(R.string.autostart_consent_message)
                    .setPositiveButton(R.string.autostart_consent_allow, (dialog, which) -> {
                        sharedPref.edit().putBoolean("autoStartApproved", true).apply();
                        openBatterySettings(null);
                    })
                    .setNegativeButton(R.string.autostart_consent_cancel, (dialog, which) -> autoStartSwitch.setChecked(false))
                    .show();
        });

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

        android.widget.RadioButton walkMode = findViewById(R.id.rb_walk);
        android.widget.RadioButton vehicleMode = findViewById(R.id.rb_vehicle);
        String savedMovement = sharedPref.getString("movementMode", sharedPref.getBoolean("mockSpeed", true) ? "vehicle" : "walk");
        walkMode.setChecked("walk".equals(savedMovement));
        vehicleMode.setChecked(!"walk".equals(savedMovement));
        android.widget.RadioGroup movementGroup = findViewById(R.id.rg_movement_mode);
        movementGroup.setOnCheckedChangeListener((group, checkedId) -> {
            boolean vehicle = checkedId == R.id.rb_vehicle;
            sharedPref.edit().putString("movementMode", vehicle ? "vehicle" : "walk").putBoolean("mockSpeed", true).apply();
        });


        Spinner mapProviderSpinner = findViewById(R.id.sp_MapProvider);
        String[] providerValues = getResources().getStringArray(R.array.map_provider_values);
        String savedProvider = sharedPref.getString("mapProvider", MapProviderUtil.getDefaultMapProvider(Locale.getDefault()));
        int providerIndex = 0;
        for (int i = 0; i < providerValues.length; i++) {
            if (providerValues[i].equals(savedProvider)) { providerIndex = i; break; }
        }
        mapProviderSpinner.setSelection(providerIndex);
        mapProviderSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                sharedPref.edit().putString("mapProvider", providerValues[position]).apply();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    public void openBatterySettings(View view) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
                if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
                    startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + getPackageName())));
                } else startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            } else startActivity(new Intent(Settings.ACTION_SETTINGS));
        } catch (Exception e) { Toast.makeText(this, "بازکردن تنظیمات باتری ممکن نیست", Toast.LENGTH_LONG).show(); }
    }

    public void openMockLocationSettings(View view) {
        try { startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)); }
        catch (Exception e) { openUrl("https://developer.android.com/studio/debug/dev-options?hl=en-419"); }
    }

    public void showAutoStartHelp(View view) {
        new AlertDialog.Builder(this).setTitle("اجرای خودکار برنامه")
          .setMessage("در تنظیمات گوشی، بخش برنامه‌ها و سپس مجوزهای شروع خودکار/اجرای پس‌زمینه را پیدا کنید و برای مسافر جعلی فعال کنید. نام و محل این گزینه در گوشی‌های Xiaomi، Samsung، Oppo و سایر سازندگان متفاوت است. محدودیت باتری را نیز غیرفعال کنید. توجه: هیچ برنامه‌ای نمی‌تواند پس از توقف اجباری (Force Stop) خودش را دوباره اجرا کند؛ پس از آن باید برنامه را دستی باز کنید. ")
          .setPositiveButton("تنظیمات باتری", (d,w) -> openBatterySettings(null)).setNegativeButton("بستن", null).show();
    }

    public void openMockGuide(View view) { openUrl("https://developer.android.com/studio/debug/dev-options?hl=en-419"); }
    public void openCoffee(View view) { openUrl("https://coffeebede.com/shahabsystem"); }
    public void openDonation(View view) { openUrl("https://reymit.ir/shahabsystem"); }
    private void openUrl(String url) { try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { Toast.makeText(this, "امکان بازکردن پیوند وجود ندارد", Toast.LENGTH_SHORT).show(); } }



}

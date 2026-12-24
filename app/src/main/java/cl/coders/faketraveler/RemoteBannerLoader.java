package cl.coders.faketraveler;

import android.content.Context;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Loads the remotely managed banner only when the central config enables it. */
public final class RemoteBannerLoader {
    private static final String CONFIG_URL = "https://github.com/shahabsystem/Timegoo/raw/refs/heads/main/timegoo-config.json";
    private static final String DEFAULT_BANNER_URL = "https://github.com/shahabsystem/Timegoo/raw/refs/heads/main/banner.html";
    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool();

    private RemoteBannerLoader() {}

    public static void load(Context context, WebView banner, @Nullable TextView title) {
        banner.setVisibility(View.GONE);
        if (title != null) title.setVisibility(View.GONE);
        EXECUTOR.execute(() -> {
            HttpURLConnection configConnection = null;
            HttpURLConnection bannerConnection = null;
            try {
                JSONObject config = new JSONObject(readUrl(CONFIG_URL));
                // The published config uses banner_enabled. Keep aliases for older configs.
                boolean enabled = config.optBoolean("banner_enabled",
                        config.optBoolean("enabled", config.optBoolean("active", false)));
                if (!enabled) return;

                String bannerUrl = config.optString("banner_html_url", DEFAULT_BANNER_URL);
                if (bannerUrl.isBlank()) bannerUrl = DEFAULT_BANNER_URL;
                String html = readUrl(bannerUrl);
                String finalHtml = html;
                String finalBaseUrl = bannerUrl.substring(0, bannerUrl.lastIndexOf('/') + 1);
                banner.post(() -> {
                    WebSettings settings = banner.getSettings();
                    settings.setJavaScriptEnabled(false);
                    settings.setDomStorageEnabled(false);
                    settings.setAllowFileAccess(false);
                    settings.setAllowContentAccess(false);
                    banner.loadDataWithBaseURL(finalBaseUrl, finalHtml, "text/html", "UTF-8", null);
                    banner.setVisibility(View.VISIBLE);
                    if (title != null) title.setVisibility(View.VISIBLE);
                });
            } catch (Exception ignored) {
                banner.post(() -> {
                    banner.setVisibility(View.GONE);
                    if (title != null) title.setVisibility(View.GONE);
                });
            } finally {
                if (configConnection != null) configConnection.disconnect();
                if (bannerConnection != null) bannerConnection.disconnect();
            }
        });
    }

    private static String readUrl(String address) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "FakeTraveler/2.3");
        try (InputStream in = connection.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            return out.toString(StandardCharsets.UTF_8.name());
        } finally {
            connection.disconnect();
        }
    }
}

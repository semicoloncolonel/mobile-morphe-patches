package semicoloncolonel.mobilestream.extension.straitstimes;

import android.util.Log;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Diagnostic hook for The Straits Times Remote Config.
 *
 * Every Remote Config value the Dart side reads crosses the Pigeon bridge through
 * FirebaseRemoteConfigPlugin.parseParameters(Map), whose argument is a
 * Map&lt;String, FirebaseRemoteConfigValue&gt;. {@link #process(Map)} is invoked there and
 * logs each key, its string value, and its source ("remote", "default", or "static") to
 * logcat under the tag {@value #TAG}.
 *
 * This build only observes; it does not change any value. The source tells us whether a
 * re-signed build still fetches live Remote Config ("remote") or falls back to the bundled
 * defaults ("default"), and the dump shows which key, if any, gates the subscribe banner.
 */
@SuppressWarnings("unused")
public final class RemoteConfigGate {
    private static final String TAG = "STRCDUMP";

    private RemoteConfigGate() {}

    public static void process(Map<String, ?> parameters) {
        if (parameters == null) {
            Log.i(TAG, "parseParameters called with null map");
            return;
        }
        try {
            Log.i(TAG, "=== parseParameters: " + parameters.size() + " keys ===");
            for (Map.Entry<String, ?> entry : parameters.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                String asString = read(value, "asString");
                String source = read(value, "getSource");
                Log.i(TAG, key + " [" + source + "] = " + truncate(asString));
            }
            Log.i(TAG, "=== end parseParameters ===");
        } catch (Throwable t) {
            // Never let the diagnostic disturb the app.
            Log.i(TAG, "dump failed: " + t);
        }
    }

    private static String read(Object value, String methodName) {
        if (value == null) return "<null>";
        try {
            Method m = value.getClass().getMethod(methodName);
            Object result = m.invoke(value);
            return String.valueOf(result);
        } catch (Throwable t) {
            return "<" + methodName + " failed: " + t.getClass().getSimpleName() + ">";
        }
    }

    private static String truncate(String s) {
        if (s == null) return "<null>";
        if (s.length() <= 400) return s;
        return s.substring(0, 400) + "…(" + s.length() + " chars)";
    }
}

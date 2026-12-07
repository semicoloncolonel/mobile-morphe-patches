package semicoloncolonel.mobilestream.extension.shared.misc;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.provider.Settings;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * "Respect rotation lock" for Fandango at Home and Fox One, whose players ask
 * for sensor orientations, which turn the screen with the phone even when
 * auto-rotate is off. RotationLock, used by the other "Respect rotation lock"
 * patches, turns SENSOR into USER, which would put Fox One's full-screen player back to
 * the locked rotation. This class keeps the screen where it is instead.
 *
 * SENSOR_LANDSCAPE and SENSOR_PORTRAIT become USER_LANDSCAPE and
 * USER_PORTRAIT: the screen still turns to the side the app wants, but flips
 * between its two ends only while auto-rotate is on. SENSOR and FULL_SENSOR
 * are dropped while auto-rotate is off, so the orientation the app set before
 * stays in place; with auto-rotate on they pass through unchanged.
 *
 * Each activity's last request is remembered, and a read returns it while the
 * value actually in effect is the one this class chose for it, so an app that
 * compares the orientation with the value it asked for still finds it.
 */
@SuppressWarnings("unused")
public final class FixedRotationLock {
    private static final Map<Activity, int[]> REQUESTS = new WeakHashMap<>();

    private FixedRotationLock() {
    }

    /** Replaces Activity.setRequestedOrientation(int). */
    public static void setRequestedOrientation(Activity activity, int orientation) {
        int applied = applied(activity, orientation);
        synchronized (REQUESTS) {
            REQUESTS.put(activity, new int[]{orientation, applied});
        }
        if (applied != activity.getRequestedOrientation()) {
            activity.setRequestedOrientation(applied);
        }
    }

    /** Replaces Activity.getRequestedOrientation(). */
    public static int getRequestedOrientation(Activity activity) {
        int actual = activity.getRequestedOrientation();
        int[] request;
        synchronized (REQUESTS) {
            request = REQUESTS.get(activity);
        }
        if (request != null && request[1] == actual) return request[0];
        return actual;
    }

    private static int applied(Activity activity, int orientation) {
        switch (orientation) {
            case ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE:
                return ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE;
            case ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT:
                return ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT;
            case ActivityInfo.SCREEN_ORIENTATION_SENSOR:
            case ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR:
                return autoRotate(activity) ? orientation : activity.getRequestedOrientation();
            default:
                return orientation;
        }
    }

    private static boolean autoRotate(Activity activity) {
        try {
            return Settings.System.getInt(activity.getContentResolver(),
                    Settings.System.ACCELEROMETER_ROTATION, 1) == 1;
        } catch (Throwable t) {
            return true;
        }
    }
}

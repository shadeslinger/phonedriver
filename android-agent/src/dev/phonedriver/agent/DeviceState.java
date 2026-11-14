package dev.phonedriver.agent;

import android.view.accessibility.AccessibilityWindowInfo;
import com.genymobile.scrcpy.wrappers.ServiceManager;
import java.util.List;
import org.json.JSONObject;

final class DeviceState {
    static JSONObject state() {
        boolean imeVisible = false;
        String foreground = null;
        List<AccessibilityWindowInfo> windows = Accessibility.windows();
        for (AccessibilityWindowInfo w : windows) {
            if (w.getType() == AccessibilityWindowInfo.TYPE_INPUT_METHOD) {
                imeVisible = true;
            }
            if (foreground == null && w.getType() == AccessibilityWindowInfo.TYPE_APPLICATION && w.isActive()) {
                foreground = Accessibility.packageOf(w);
            }
        }
        JSONObject r = new JSONObject();
        putLock(r);
        Json.put(r, "ime_visible", imeVisible);
        Json.put(r, "foreground", foreground == null ? JSONObject.NULL : foreground);
        return r;
    }

    static JSONObject power() {
        JSONObject r = new JSONObject();
        putLock(r);
        boolean focused = false;
        for (AccessibilityWindowInfo w : Accessibility.windows()) {
            focused |= w.isFocused();
        }
        Json.put(r, "focused", focused);
        return r;
    }

    static boolean locked() {
        return Hidden.active() ? !Hidden.awake() : Keyguard.locked();
    }

    private static void putLock(JSONObject r) {
        if (Hidden.active()) {
            // A hidden display that is off wakes only when the human unlocks the phone, so it reads as a PIN lock:
            // the host then asks the human, where a dark screen would make it wake the phone's own screen and a
            // swipe-only lock would make it swipe on the hidden display.
            boolean asleep = !Hidden.awake();
            Json.put(r, "screen_on", true);
            Json.put(r, "locked", asleep);
            Json.put(r, "secure_keyguard", asleep);
            return;
        }
        Json.put(r, "screen_on", ServiceManager.getPowerManager().isScreenOn(0));
        Json.put(r, "locked", Keyguard.locked());
        Json.put(r, "secure_keyguard", Keyguard.secure());
    }

    private DeviceState() {}
}

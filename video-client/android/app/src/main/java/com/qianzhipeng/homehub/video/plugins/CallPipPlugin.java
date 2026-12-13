package com.qianzhipeng.homehub.video.plugins;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.qianzhipeng.homehub.video.MainActivity;

@CapacitorPlugin(name = "CallPip")
public class CallPipPlugin extends Plugin {
    @PluginMethod
    public void setEnabled(PluginCall call) {
        boolean enabled = call.getBoolean("enabled", false);
        if (getActivity() instanceof MainActivity) {
            MainActivity activity = (MainActivity) getActivity();
            activity.runOnUiThread(() -> activity.setCallPipEnabled(enabled));
        }
        call.resolve(new JSObject());
    }
}

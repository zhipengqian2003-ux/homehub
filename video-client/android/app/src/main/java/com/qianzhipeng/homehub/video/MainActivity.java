package com.qianzhipeng.homehub.video;

import android.os.Bundle;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.app.PictureInPictureParams;
import android.util.Rational;
import androidx.activity.EdgeToEdge;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;
import com.qianzhipeng.homehub.video.plugins.CallPipPlugin;

public class MainActivity extends BridgeActivity {
    private boolean callPipEnabled = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(CallPipPlugin.class);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        hideSystemBars();

        // Local network access became a runtime permission for apps targeting API 37.
        if (android.os.Build.VERSION.SDK_INT >= 37
                && checkSelfPermission("android.permission.ACCESS_LOCAL_NETWORK")
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{"android.permission.ACCESS_LOCAL_NETWORK"},
                    1001);
        }
    }

    public void setCallPipEnabled(boolean enabled) {
        callPipEnabled = enabled;
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            PictureInPictureParams.Builder params = new PictureInPictureParams.Builder()
                    .setAspectRatio(new Rational(9, 16));
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                params.setAutoEnterEnabled(enabled);
            }
            setPictureInPictureParams(params.build());
        }
    }

    @Override
    public void onUserLeaveHint() {
        super.onUserLeaveHint();
        if (callPipEnabled && android.os.Build.VERSION.SDK_INT >= 26
                && android.os.Build.VERSION.SDK_INT < 31) {
            enterPictureInPictureMode(
                    new PictureInPictureParams.Builder()
                            .setAspectRatio(new Rational(9, 16))
                            .build());
        }
    }

    @Override
    public void onPictureInPictureModeChanged(boolean inPipMode, Configuration newConfig) {
        super.onPictureInPictureModeChanged(inPipMode, newConfig);
        if (bridge != null && bridge.getWebView() != null) {
            String script = "window.dispatchEvent(new CustomEvent('homehub-pip-change', {detail: {active: "
                    + inPipMode + "}}));";
            bridge.getWebView().evaluateJavascript(script, null);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && !isInPictureInPictureMode()) {
            hideSystemBars();
        }
    }

    private void hideSystemBars() {
        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.hide(WindowInsetsCompat.Type.systemBars());
        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }

}

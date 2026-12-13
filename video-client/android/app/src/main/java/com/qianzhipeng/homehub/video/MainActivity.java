package com.qianzhipeng.homehub.video;

import android.os.Bundle;
import android.content.pm.PackageManager;
import androidx.activity.EdgeToEdge;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Local network access became a runtime permission for apps targeting API 37.
        if (android.os.Build.VERSION.SDK_INT >= 37
                && checkSelfPermission("android.permission.ACCESS_LOCAL_NETWORK")
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{"android.permission.ACCESS_LOCAL_NETWORK"},
                    1001);
        }
    }
}

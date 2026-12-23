package io.github.rajbb429.ribwork;

import android.content.Intent;
import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(RibworkPlugin.class);
        // A task first opened from the widget keeps that link. Reopening it from Recents, or
        // after Android closed the app, shouldn't start another session by itself.
        Intent intent = getIntent();
        boolean fromRecents = (intent.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0;
        if (savedInstanceState != null || fromRecents) intent.setData(null);
        super.onCreate(savedInstanceState);
    }
}

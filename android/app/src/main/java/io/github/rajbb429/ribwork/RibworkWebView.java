package io.github.rajbb429.ribwork;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import com.getcapacitor.CapacitorWebView;

/**
 * Android slows a hidden page's timers, which would delay the voice and vibration cues once the
 * phone is locked. While a session runs, this view keeps telling the page it is visible.
 */
public class RibworkWebView extends CapacitorWebView {

    private boolean sessionRunning = false;
    private int windowVisibility = View.VISIBLE;

    public RibworkWebView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setSessionRunning(boolean running) {
        if (sessionRunning == running) return;
        sessionRunning = running;
        super.onWindowVisibilityChanged(running ? View.VISIBLE : windowVisibility);
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        windowVisibility = visibility;
        super.onWindowVisibilityChanged(sessionRunning ? View.VISIBLE : visibility);
    }
}

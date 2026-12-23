package io.github.rajbb429.ribwork;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import androidx.core.content.ContextCompat;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;

/** What the page asks of Android: keep a session going with the phone locked, and ask for a rating. */
@CapacitorPlugin(name = "Ribwork")
public class RibworkPlugin extends Plugin {

    private static RibworkPlugin current;

    @Override
    public void load() {
        current = this;
    }

    @Override
    protected void handleOnDestroy() {
        if (current == this) current = null;
        // The page is gone, so there is no session left to keep alive.
        getContext().stopService(new Intent(getContext(), SessionService.class));
    }

    /** The notification's End button. */
    static void endFromNotification() {
        RibworkPlugin plugin = current;
        if (plugin != null) plugin.notifyListeners("endSession", new JSObject());
    }

    /** seconds: time left in the session, or 0 when it is open-ended. */
    @PluginMethod
    public void startSession(PluginCall call) {
        Context context = getContext();
        Intent intent = new Intent(context, SessionService.class)
            .putExtra(SessionService.EXTRA_TITLE, call.getString("title", ""))
            .putExtra(SessionService.EXTRA_SECONDS, call.getInt("seconds", 0));
        try {
            ContextCompat.startForegroundService(context, intent);
        } catch (IllegalStateException e) {
            // Android refuses this when the app isn't on screen; the session still runs on screen.
            call.reject("Can't keep the session running in the background", e);
            return;
        }
        setPageRunning(true);
        call.resolve();
    }

    @PluginMethod
    public void stopSession(PluginCall call) {
        setPageRunning(false);
        SessionService.stop(getContext());
        call.resolve();
    }

    private void setPageRunning(boolean running) {
        getActivity().runOnUiThread(() -> {
            View view = getBridge().getWebView();
            if (view instanceof RibworkWebView) ((RibworkWebView) view).setSessionRunning(running);
        });
    }

    /** Google Play decides whether its rating card really appears, and never says which. */
    @PluginMethod
    public void requestReview(PluginCall call) {
        ReviewManager manager = ReviewManagerFactory.create(getContext());
        manager.requestReviewFlow().addOnCompleteListener(request -> {
            if (!request.isSuccessful() || getActivity() == null) {
                call.resolve();
                return;
            }
            manager.launchReviewFlow(getActivity(), request.getResult()).addOnCompleteListener(done -> call.resolve());
        });
    }
}

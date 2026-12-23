package io.github.rajbb429.ribwork;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;

/**
 * Runs only while a breathing session does. The page still plays the sound; this service and its
 * notification stop Android from pausing the app when the screen turns off.
 */
public class SessionService extends Service {

    static final String EXTRA_TITLE = "title";
    static final String EXTRA_SECONDS = "seconds";
    private static final String ACTION_STOP = "io.github.rajbb429.ribwork.STOP";
    private static final String ACTION_END = "io.github.rajbb429.ribwork.END";
    private static final String CHANNEL = "session";
    private static final int NOTE_ID = 201;
    private static final int OPEN_ENDED_SECONDS = 3 * 60 * 60;

    private static boolean running = false;
    private PowerManager.WakeLock wakeLock;
    private String title = "";

    /**
     * Stops through onStartCommand, so a stop that comes right after a start can't arrive before
     * the service has shown its notification (Android crashes apps that skip that step).
     */
    static void stop(Context context) {
        Intent intent = new Intent(context, SessionService.class);
        try {
            context.startService(intent.setAction(ACTION_STOP));
        } catch (IllegalStateException e) {
            if (running) context.stopService(new Intent(context, SessionService.class));
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_STOP : intent.getAction();
        boolean starting = action == null;
        if (starting) title = intent.getStringExtra(EXTRA_TITLE);

        if (starting || running) showNotification();
        if (starting) {
            running = true;
            int seconds = intent.getIntExtra(EXTRA_SECONDS, 0);
            holdWakeLock(seconds > 0 ? seconds + 60 : OPEN_ENDED_SECONDS);
            return START_NOT_STICKY;
        }
        if (ACTION_END.equals(action)) RibworkPlugin.endFromNotification();
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE);
        stopSelf();
        return START_NOT_STICKY;
    }

    private void showNotification() {
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ? ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK : 0;
        ServiceCompat.startForeground(this, NOTE_ID, buildNotification(), type);
    }

    private Notification buildNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL,
                getString(R.string.session_channel),
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setShowBadge(false);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
        // The same intent as tapping the app icon, so it returns to the running session.
        Intent open = getPackageManager().getLaunchIntentForPackage(getPackageName());
        PendingIntent openApp = PendingIntent.getActivity(this, 0, open, PendingIntent.FLAG_IMMUTABLE);
        Intent end = new Intent(this, SessionService.class).setAction(ACTION_END);
        PendingIntent endSession = PendingIntent.getService(this, 1, end, PendingIntent.FLAG_IMMUTABLE);
        return new NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_ribwork)
            .setContentTitle(title)
            .setContentText(getString(R.string.session_text))
            .setContentIntent(openApp)
            .addAction(0, getString(R.string.session_end), endSession)
            .setOngoing(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build();
    }

    private void holdWakeLock(long seconds) {
        releaseWakeLock();
        PowerManager power = getSystemService(PowerManager.class);
        wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "ribwork:session");
        wakeLock.setReferenceCounted(false);
        wakeLock.acquire(seconds * 1000L);
    }

    private void releaseWakeLock() {
        if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        wakeLock = null;
    }

    /** Swiping the app away closes the page, so the session is over. */
    @Override
    public void onTaskRemoved(Intent rootIntent) {
        stopSelf();
    }

    @Override
    public void onDestroy() {
        running = false;
        releaseWakeLock();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

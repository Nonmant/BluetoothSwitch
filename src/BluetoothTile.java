package local.anbolt.bluetooth;

import android.app.*;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.os.*;
import android.service.quicksettings.*;

public final class BluetoothTile extends TileService {
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean listening, busy;

    static boolean enabled(Context context) {
        return context.getSystemService(BluetoothManager.class).getAdapter().isEnabled();
    }

    private void render() {
        Tile tile = getQsTile();
        if (!listening || tile == null) return;
        boolean on = enabled(this);
        tile.setLabel("Bluetooth");
        tile.setState(on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setStateDescription(on ? "On" : "Off");
        tile.updateTile();
    }

    private final Runnable refresh = new Runnable() {
        @Override public void run() {
            Tile tile = getQsTile();
            if (tile != null && enabled(BluetoothTile.this) != (tile.getState() == Tile.STATE_ACTIVE)) render();
            main.postDelayed(this, 1000);
        }
    };

    @Override public void onStartListening() {
        if (!listening) main.postDelayed(refresh, 1000);
        listening = true;
        render();
    }

    @Override public void onStopListening() {
        listening = false;
        main.removeCallbacks(refresh);
    }

    @Override public void onClick() {
        if (isLocked()) unlockAndRun(this::toggle);
        else toggle();
    }

    private void signal(NotificationManager manager, int id, String keyword) {
        manager.notify(id, new Notification.Builder(this, "signals")
            .setSmallIcon(R.drawable.bluetooth).setContentTitle("Bluetooth switch")
            .setContentText(keyword).setTimeoutAfter(2500)
            .setLocalOnly(true).setOnlyAlertOnce(true).build());
    }

    private void error(String label) {
        Tile tile = getQsTile();
        if (listening && tile != null) {
            tile.setLabel(label);
            tile.updateTile();
        }
    }

    private void toggle() {
        if (busy) return;
        NotificationManager manager = getSystemService(NotificationManager.class);
        NotificationChannel channel = new NotificationChannel("signals", "Routine signals", NotificationManager.IMPORTANCE_MIN);
        channel.setSound(null, null);
        channel.setShowBadge(false);
        channel.enableVibration(false);
        manager.createNotificationChannel(channel);
        if (!manager.areNotificationsEnabled() || manager.getNotificationChannel("signals").getImportance() == 0) {
            error("Allow notifications");
            return;
        }
        boolean target = !enabled(this);
        busy = true;
        signal(manager, 1, target ? "RadioOn" : "RadioOff");
        long deadline = SystemClock.elapsedRealtime() + 8000;
        main.postDelayed(new Runnable() {
            @Override public void run() {
                if (enabled(BluetoothTile.this) == target) {
                    manager.cancel(1);
                    busy = false;
                    render();
                    if (target && getSharedPreferences("Setup", MODE_PRIVATE).getBoolean("preferred", false))
                        signal(manager, 2, "AudioLink");
                } else if (SystemClock.elapsedRealtime() < deadline) {
                    main.postDelayed(this, 200);
                } else {
                    busy = false;
                    error("Check routines");
                }
            }
        }, 200);
    }
}

package local.anbolt.bluetooth;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public final class Setup extends Activity {
    private TextView status;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        int pad=Math.round(20*getResources().getDisplayMetrics().density);
        ScrollView scroll=new ScrollView(this);
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(pad,pad,pad,pad);
        scroll.addView(l); setContentView(scroll);
        TextView title=new TextView(this);
        title.setText("Bluetooth switch"); title.setTextSize(26); l.addView(title);
        status=new TextView(this); status.setTextColor(0xff76e5c4); status.setTextSize(16); l.addView(status);
        TextView info=new TextView(this);
        info.setPadding(0,pad,0,pad);
        info.setText("Tap the small Bluetooth tile to turn Bluetooth on or off. Use Samsung’s large button to pair a new device.\n\nIn Modes and Routines, create two routines triggered by a notification from Bluetooth switch containing the matching keyword.\n\nRadioOn → Bluetooth on\nRadioOff → Bluetooth off");
        info.setTextSize(15); l.addView(info);
        SharedPreferences prefs=getSharedPreferences("Setup",MODE_PRIVATE);
        Switch prefer=new Switch(this);
        prefer.setText("Connect a preferred device");
        prefer.setChecked(prefs.getBoolean("preferred",false));
        prefer.setOnCheckedChangeListener((v,on)->prefs.edit().putBoolean("preferred",on).apply());
        l.addView(prefer);
        TextView note=new TextView(this);
        note.setText("Optional. After Bluetooth turns on, send AudioLink. Create a third routine for this keyword and choose a paired device under “Connect to a Bluetooth device”.");
        note.setPadding(0,pad/2,0,pad); note.setTextSize(15); l.addView(note);
        Button add=new Button(this); add.setText("Add to Quick Settings"); l.addView(add);
        add.setOnClickListener(v->getSystemService(StatusBarManager.class).requestAddTileService(
            new ComponentName(this,BluetoothTile.class),"Bluetooth",Icon.createWithResource(this,R.drawable.bluetooth),getMainExecutor(),r->{}));
        Button bt=new Button(this); bt.setText("Bluetooth settings"); l.addView(bt);
        bt.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
        Button routines=new Button(this); routines.setText("Samsung Routines"); l.addView(routines);
        routines.setOnClickListener(v->startActivity(new Intent("com.samsung.android.app.routines.action.LAUNCH_ROUTINE_TAB").setPackage("com.samsung.android.app.routines")));
        if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},1);
    }
    @Override public void onResume() {
        super.onResume();
        status.setText(BluetoothTile.enabled(this) ? "Bluetooth is on" : "Bluetooth is off");
    }
}

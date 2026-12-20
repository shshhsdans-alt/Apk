package com.fcautoplay;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.projection.MediaProjectionManager;
import android.media.projection.MediaProjectionConfig;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ScrollView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private RadioButton right;
    private CheckBox learned;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER); page.setPadding(24,12,24,12);
        TextView title=new TextView(this); title.setText("FC Auto • experimental"); title.setTextSize(24); page.addView(title);
        TextView info=new TextView(this);
        info.setText("Experimental prototype using the supplied A12 layout. Enable controls, then allow screen capture. Trained steering can fall back to standard steering. Match performance is unverified.");
        info.setGravity(Gravity.CENTER); page.addView(info);
        RadioGroup direction=new RadioGroup(this); direction.setOrientation(RadioGroup.HORIZONTAL); direction.setGravity(Gravity.CENTER);
        right=new RadioButton(this); right.setText("Attack right"); right.setChecked(true); direction.addView(right);
        RadioButton left=new RadioButton(this); left.setText("Attack left"); direction.addView(left); page.addView(direction);
        learned=new CheckBox(this); learned.setText("Experimental trained steering (right only; may fall back)"); page.addView(learned);
        Button access=new Button(this); access.setText("1. Enable control service");
        access.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); page.addView(access);
        Button start=new Button(this); start.setText("2. Start and open FC Mobile");
        start.setOnClickListener(v -> startCapture()); page.addView(start);
        Button stop=new Button(this); stop.setText("Stop autoplay");
        stop.setOnClickListener(v -> { stopService(new Intent(this,CaptureService.class)); Toast.makeText(this,"Stopped",Toast.LENGTH_SHORT).show(); }); page.addView(stop);
        ScrollView scroll=new ScrollView(this); scroll.addView(page); setContentView(scroll);
        if (Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},20);
    }
    private void startCapture() {
        if (ControlService.instance==null) { Toast.makeText(this,"Enable FC Auto controls in Accessibility first",Toast.LENGTH_LONG).show(); return; }
        if (getPackageManager().getLaunchIntentForPackage("com.ea.gp.fifamobile")==null) { Toast.makeText(this,"FC Mobile was not found on this phone",Toast.LENGTH_LONG).show(); return; }
        stopService(new Intent(this,CaptureService.class));
        MediaProjectionManager manager=getSystemService(MediaProjectionManager.class);
        Intent request=Build.VERSION.SDK_INT>=34
                ? manager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())
                : manager.createScreenCaptureIntent();
        startActivityForResult(request,10);
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request,result,data);
        if (request!=10 || result!=RESULT_OK || data==null) return;
        Intent service=new Intent(this,CaptureService.class).putExtra("result",result).putExtra("data",data).putExtra("right",right.isChecked()).putExtra("learned",learned.isChecked());
        startForegroundService(service);
        Intent game=getPackageManager().getLaunchIntentForPackage("com.ea.gp.fifamobile");
        if (game!=null) startActivity(game);
    }
}

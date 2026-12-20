package com.fcautoplay;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import java.nio.ByteBuffer;

public final class CaptureService extends Service {
    private static final String STOP="com.fcautoplay.STOP";
    private MediaProjection projection;
    private VirtualDisplay display;
    private ImageReader reader;
    private HandlerThread worker;
    private boolean attackRight, learned;
    private volatile boolean stopping;
    private int width,height,step,stable;
    private long lastCheck;
    private MatchVision.Observation previous;

    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent==null || STOP.equals(intent.getAction())) { stopSelf(); return START_NOT_STICKY; }
        startForeground(1,notification());
        if (projection!=null) { stopSelf(); return START_NOT_STICKY; }
        Intent token=intent.getParcelableExtra("data");
        if (token==null) { stopSelf(); return START_NOT_STICKY; }
        attackRight=intent.getBooleanExtra("right",true);
        learned=intent.getBooleanExtra("learned",false);
        try {
            projection=getSystemService(MediaProjectionManager.class).getMediaProjection(intent.getIntExtra("result",0),token);
            if (projection==null) { stopSelf(); return START_NOT_STICKY; }
            projection.registerCallback(new MediaProjection.Callback() {
                @Override public void onStop() { stopSelf(); }
            },new Handler(getMainLooper()));
            DisplayMetrics metrics=new DisplayMetrics();
            ((WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(metrics);
            width=metrics.widthPixels; height=metrics.heightPixels;
            if (width<=height) { stopSelf(); return START_NOT_STICKY; }
            worker=new HandlerThread("screen-analysis"); worker.start();
            reader=ImageReader.newInstance(width,height,PixelFormat.RGBA_8888,2);
            reader.setOnImageAvailableListener(r -> analyze(r),new Handler(worker.getLooper()));
            display=projection.createVirtualDisplay("FC Auto",width,height,metrics.densityDpi,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,null);
        } catch (RuntimeException ex) { stopSelf(); }
        return START_NOT_STICKY;
    }
    private Notification notification() {
        NotificationManager manager=getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel("autoplay","Autoplay",NotificationManager.IMPORTANCE_LOW));
        Intent open=new Intent(this,MainActivity.class);
        PendingIntent show=PendingIntent.getActivity(this,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Intent stop=new Intent(this,CaptureService.class).setAction(STOP);
        PendingIntent stopAction=PendingIntent.getService(this,1,stop,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this,"autoplay").setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle("FC Auto is running")
                .setContentText("Experimental controls active only in FC Mobile")
                .setContentIntent(show).setOngoing(true)
                .addAction(new Notification.Action.Builder(null,"Stop",stopAction).build()).build();
    }
    private void analyze(ImageReader source) {
        Image image=null;
        try {
            image=source.acquireLatestImage();
            if (image==null || stopping) return;
            long now=SystemClock.elapsedRealtime();
            ControlService controls=ControlService.instance;
            if (controls==null || !controls.gameIsForeground()) { previous=null; stable=0; return; }
            if (now-lastCheck<800) return;
            lastCheck=now;
            Image.Plane plane=image.getPlanes()[0];
            ByteBuffer bytes=plane.getBuffer(); int row=plane.getRowStride(), pixel=plane.getPixelStride();
            int[] frame=new int[854*480];
            // Reference footage has a 53px lower letterbox; map the entire phone screen above it.
            for (int y=0;y<427;y++) {
                int sy=Math.min(height-1,y*height/427);
                for (int x=0;x<854;x++) {
                    int sx=Math.min(width-1,x*width/854), offset=sy*row+sx*pixel;
                    if (offset+2>=bytes.limit()) return;
                    int r=bytes.get(offset)&255,g=bytes.get(offset+1)&255,b=bytes.get(offset+2)&255;
                    frame[y*854+x]=0xff000000|(r<<16)|(g<<8)|b;
                }
            }
            MatchVision.Observation current=MatchVision.inspect(frame);
            if (current==null) { previous=null; stable=0; return; }
            if (previous!=null && current.mode==previous.mode && Math.abs(current.playerX-previous.playerX)<.15f && Math.abs(current.playerY-previous.playerY)<.15f) stable++;
            else stable=0;
            previous=current;
            if (!stopping && stable>=1) controls.play(current,attackRight,width,height,step++,frame,learned);
        } catch (IllegalStateException ignored) {
            previous=null; stable=0;
        } finally { if (image!=null) image.close(); }
    }
    @Override public void onDestroy() {
        stopping=true;
        if (reader!=null) { reader.setOnImageAvailableListener(null,null); reader.close(); }
        if (display!=null) display.release();
        if (projection!=null) projection.stop();
        if (worker!=null) worker.quitSafely();
        super.onDestroy();
    }
}

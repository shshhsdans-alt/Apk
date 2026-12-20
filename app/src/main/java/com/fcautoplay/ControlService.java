package com.fcautoplay;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

public final class ControlService extends AccessibilityService {
    static volatile ControlService instance;
    private static final String GAME = "com.ea.gp.fifamobile";
    @Override public void onServiceConnected() { instance=this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
    @Override public void onDestroy() { if (instance==this) instance=null; super.onDestroy(); }
    boolean gameIsForeground() {
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if (root==null) return false;
        CharSequence pkg=root.getPackageName();
        boolean result=pkg!=null && GAME.contentEquals(pkg);
        root.recycle();
        return result;
    }
    void play(MatchVision.Observation observation, boolean right, int width, int height, int step, int[] frame, boolean learned) {
        if (!gameIsForeground() || observation==null) return;
        GestureDescription.Builder gesture=new GestureDescription.Builder();
        float actionX, actionY;
        long actionDuration=90;
        if (observation.mode == MatchVision.Mode.ATTACK) {
            boolean shootingRange=AttackVision.shootingRange(frame,observation.playerX,observation.playerY,right);
            AttackPolicy.Decision decision=AttackPolicy.decide(observation.playerY,step,shootingRange);
            Path move=new Path();
            float x=width*AttackControls.STICK_X, y=height*AttackControls.STICK_Y;
            move.moveTo(x,y);
            float dx=(right?1:-1)*width*.043f, dy=height*decision.vertical;
            SteeringModel.Motion motion=learned ? SteeringModel.predict(frame,observation.playerX,observation.playerY,right) : null;
            if (motion!=null) { dx=width*(50f/854f)*motion.x; dy=height*(50f/427f)*motion.y; }
            move.lineTo(x+dx,y+dy);
            gesture.addStroke(new GestureDescription.StrokeDescription(move,0,600));
            AttackControls.Point button=AttackControls.button(decision.action);
            actionX=button.x; actionY=button.y;
            if (decision.action==AttackPolicy.Action.SPRINT) actionDuration=600;
        } else {
            // Switch periodically and otherwise use the game's assisted pressure control.
            if (step%4==0) { actionX=.782f; actionY=368f/427f; }
            else { actionX=.95f; actionY=361f/427f; }
        }
        Path tap=new Path(); tap.moveTo(width*actionX,height*actionY);
        gesture.addStroke(new GestureDescription.StrokeDescription(tap,0,actionDuration));
        dispatchGesture(gesture.build(),null,null);
    }
}

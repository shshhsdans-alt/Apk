package com.fcautoplay;

/** Normalized positions for the supplied Samsung A12 screenshots. */
public final class AttackControls {
    public static final float STICK_X=266f/1600, STICK_Y=485f/720;
    public static final class Point {
        public final float x,y;
        Point(float x,float y) { this.x=x; this.y=y; }
    }
    public static Point button(AttackPolicy.Action action) {
        if (action==AttackPolicy.Action.SHOOT) return new Point(1464f/1600,422f/720);
        if (action==AttackPolicy.Action.PASS) return new Point(1254f/1600,634f/720);
        return new Point(1450f/1600,620f/720);
    }
    private AttackControls() {}
}

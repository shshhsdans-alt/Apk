package com.fcautoplay;

/** A conservative, resolution-independent probe for the default control layout. */
public final class MatchVision {
    public enum Mode { ATTACK, DEFENSE, UNKNOWN }
    public static final class Observation {
        public final Mode mode;
        public final float playerX, playerY;
        Observation(Mode mode, float playerX, float playerY) {
            this.mode = mode; this.playerX = playerX; this.playerY = playerY;
        }
    }

    /** Input must be an 854x480 image of the entire landscape screen. */
    public static Observation inspect(int[] pixels) {
        final int w = 854, h = 480;
        if (pixels == null || pixels.length != w*h) return null;
        Mode mode = mode(pixels, w);
        if (mode == Mode.UNKNOWN) return null;
        boolean[] seen = new boolean[pixels.length];
        int[] queue = new int[pixels.length];
        int candidates = 0, foundX = 0, foundY = 0;
        for (int y = 58; y < 394; y++) for (int x = 85; x < 683; x++) {
            int start = y*w+x;
            if (seen[start] || !cyan(pixels[start])) continue;
            int head=0, tail=0, minX=x, maxX=x, minY=y, maxY=y, sumX=0, sumY=0;
            queue[tail++]=start; seen[start]=true;
            while (head < tail) {
                int p=queue[head++], px=p%w, py=p/w;
                minX=Math.min(minX,px); maxX=Math.max(maxX,px);
                minY=Math.min(minY,py); maxY=Math.max(maxY,py); sumX+=px; sumY+=py;
                int[] dx={1,-1,0,0}, dy={0,0,1,-1};
                for (int i=0;i<4;i++) {
                    int nx=px+dx[i], ny=py+dy[i];
                    if (nx<85 || nx>=683 || ny<58 || ny>=394) continue;
                    int n=ny*w+nx;
                    if (!seen[n] && cyan(pixels[n])) { seen[n]=true; queue[tail++]=n; }
                }
            }
            if (tail>=5 && tail<=80 && maxX-minX<=12 && maxY-minY<=12) {
                candidates++; foundX=sumX/tail; foundY=sumY/tail;
            }
        }
        return candidates == 1 ? new Observation(mode, foundX/(float)w, foundY/(float)h) : null;
    }
    private static boolean cyan(int color) {
        int r=(color>>16)&255, g=(color>>8)&255, b=color&255;
        return g>180 && b>115 && g-r>95 && b-r>50 && g>b+15;
    }
    private static Mode mode(int[] p, int w) {
        // The supplied A12 layout places the smaller labels lower than the video layout.
        int lower=0, minUser=1000, maxUser=-1, countUser=0;
        for (int y=370;y<384;y++) for (int x=637;x<702;x++) {
            if (whiteText(p[y*w+x])) {
                minUser=Math.min(minUser,x); maxUser=Math.max(maxUser,x); countUser++;
                if (y>=376) lower++;
            }
        }
        if (lower>=6) {
            int textWidth=maxUser-minUser+1;
            if (countUser>=20 && textWidth>=18 && textWidth<=27) return Mode.ATTACK;
            if (countUser>=20 && textWidth>=30 && textWidth<=42) return Mode.DEFENSE;
            return Mode.UNKNOWN;
        }
        int min=1000,max=-1,n=0;
        // Text inside the blue bottom-left action button: PASS or SWITCH.
        for (int y=360;y<376;y++) for (int x=637;x<702;x++) {
            if (whiteText(p[y*w+x])) {
                min=Math.min(min,x); max=Math.max(max,x); n++;
            }
        }
        if (n<20) return Mode.UNKNOWN;
        int width=max-min+1;
        if (width>=28 && width<=37) return Mode.ATTACK;
        if (width>=44 && width<=58) return Mode.DEFENSE;
        return Mode.UNKNOWN;
    }
    private static boolean whiteText(int c) {
        int r=(c>>16)&255,g=(c>>8)&255,b=c&255;
        return Math.min(r,Math.min(g,b))>165 && Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))<45;
    }
    private MatchVision() {}
}

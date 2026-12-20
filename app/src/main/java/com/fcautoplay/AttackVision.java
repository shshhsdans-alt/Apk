package com.fcautoplay;

/** Detects a possible attacking penalty-area boundary in the normalized game image. */
public final class AttackVision {
    private static final int W=854, H=480;

    public static boolean shootingRange(int[] frame, float playerX, float playerY, boolean right) {
        if (frame==null || frame.length!=W*H || playerX<0 || playerX>1 || playerY<0 || playerY>1) return false;
        int px=Math.round(playerX*W), py=Math.round(playerY*H), direction=right ? 1 : -1;
        int left=Math.max(8,px-160), rightEdge=Math.min(W-8,px+160);
        for (int x=left; x<=rightEdge; x++) {
            int progress=(px-x)*direction;
            if (progress < -100 || progress > 160) continue;
            int start=45, last=-100;
            for (int y=45; y<=370; y++) {
                if (!verticalLinePixel(frame,x,y)) continue;
                if (y-last>6) {
                    if (candidate(frame,x,start,last,py,direction)) return true;
                    start=y;
                }
                last=y;
            }
            if (candidate(frame,x,start,last,py,direction)) return true;
        }
        return perspectivePenalty(frame,px,py,right);
    }
    // The supplied A12 camera angle shows a slanted box boundary and visible goal net.
    private static boolean perspectivePenalty(int[] p,int px,int py,boolean right) {
        int x0=right ? 770 : 0, x1=right ? 854 : 84;
        int bright=0, longest=0;
        for (int x=x0;x<x1;x++) {
            int run=0,gap=0;
            for (int y=95;y<215;y++) {
                if (fieldWhite(p[y*W+x])) bright++;
                boolean hit=false;
                for (int dx=-1;dx<=1;dx++) {
                    int tx=x+dx;
                    if (tx>=x0 && tx<x1 && fieldWhite(p[y*W+tx])) { hit=true; break; }
                }
                if (hit) { run++; gap=0; longest=Math.max(longest,run); }
                else if (gap<2) gap++;
                else { run=0; gap=0; }
            }
        }
        if (bright<250 || longest<25) return false;
        int direction=right ? 1 : -1;
        float[] slopes={.75f,1f,1.1f,1.25f,1.4f};
        for (float slope:slopes) for (int distance=-80;distance<=170;distance+=2) {
            int center=px+direction*distance,hits=0,total=0;
            for (int y=py-25;y<=py+65;y+=2) {
                int x=Math.round(center+direction*(y-py)*slope);
                if (y<58 || y>=370 || x<2 || x>=W-2) continue;
                total++;
                for (int dx=-2;dx<=2;dx++) if (fieldWhite(p[y*W+x+dx])) { hits++; break; }
            }
            if (total>=40 && hits*100>=total*75) return true;
        }
        return false;
    }
    private static boolean fieldWhite(int c) {
        int r=(c>>16)&255,g=(c>>8)&255,b=c&255;
        return Math.min(r,Math.min(g,b))>145 && Math.max(r,Math.max(g,b))>210;
    }
    private static boolean candidate(int[] p,int x,int start,int end,int py,int direction) {
        int length=end-start+1;
        return length>=120 && length<=270 && py>=start-15 && py<=end+15 &&
                (horizontalLine(p,x,start,direction) || horizontalLine(p,x,end,direction));
    }
    private static boolean verticalLinePixel(int[] p,int x,int y) {
        for (int dx=-2;dx<=2;dx++) {
            int c=p[y*W+x+dx],r=(c>>16)&255,g=(c>>8)&255,b=c&255;
            if (Math.min(r,Math.min(g,b))>145 && Math.max(r,Math.max(g,b))>210) return true;
        }
        return false;
    }
    private static boolean horizontalLine(int[] p,int x,int y,int direction) {
        if (y<8 || y>=H-9) return false;
        int count=0;
        for (int distance=1;distance<=70;distance++) {
            int tx=x+distance*direction;
            if (tx<0 || tx>=W) break;
            int peak=0,above=765,below=765;
            for (int offset=-3;offset<=3;offset++) {
                peak=Math.max(peak,brightness(p[(y+offset)*W+tx]));
                above=Math.min(above,brightness(p[(y+offset-5)*W+tx]));
                below=Math.min(below,brightness(p[(y+offset+5)*W+tx]));
            }
            if (peak-above>60 && peak-below>60) count++;
        }
        return count>=35;
    }
    private static int brightness(int c) { return ((c>>16)&255)+((c>>8)&255)+(c&255); }
    private AttackVision() {}
}

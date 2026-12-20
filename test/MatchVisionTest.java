package com.fcautoplay;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

public final class MatchVisionTest {
    private static int[] imageWithText(int width) {
        int[] image=new int[854*480];
        for (int x=650; x<650+width; x++) image[365*854+x]=0xffeeeeee;
        for (int y=200;y<203;y++) for (int x=400;x<403;x++) image[y*854+x]=0xff20efbb;
        return image;
    }
    private static int[] userImageWithText(int width) {
        int[] image=new int[854*480];
        for (int x=650; x<650+width; x++) image[377*854+x]=0xffeeeeee;
        for (int y=200;y<203;y++) for (int x=400;x<403;x++) image[y*854+x]=0xff20efbb;
        return image;
    }
    private static void assertMode(int[] image, MatchVision.Mode mode) {
        MatchVision.Observation o=MatchVision.inspect(image);
        if (o==null || o.mode!=mode || Math.abs(o.playerX-401f/854)>.002f) throw new AssertionError("Expected " + mode);
    }
    public static void main(String[] args) throws Exception {
        if (MatchVision.inspect(new int[854*480])!=null) throw new AssertionError("blank screen must be ignored");
        assertMode(imageWithText(35),MatchVision.Mode.ATTACK);
        assertMode(imageWithText(48),MatchVision.Mode.DEFENSE);
        assertMode(userImageWithText(22),MatchVision.Mode.ATTACK);
        assertMode(userImageWithText(35),MatchVision.Mode.DEFENSE);
        if (MatchVision.inspect(userImageWithText(29))!=null) throw new AssertionError("ambiguous A12 text must be ignored");
        if (MatchVision.inspect(imageWithText(43))!=null) throw new AssertionError("ambiguous text must be ignored");
        int[] twoMarkers=imageWithText(35);
        for (int y=250;y<253;y++) for (int x=500;x<503;x++) twoMarkers[y*854+x]=0xff20efbb;
        if (MatchVision.inspect(twoMarkers)!=null) throw new AssertionError("multiple markers must be ignored");
        if (args.length!=0 && args.length!=3) throw new AssertionError("provide attack, attack, defense reference images");
        MatchVision.Mode[] expected={MatchVision.Mode.ATTACK,MatchVision.Mode.ATTACK,MatchVision.Mode.DEFENSE};
        for (int i=0;i<args.length;i++) {
            BufferedImage image=ImageIO.read(new File(args[i]));
            MatchVision.Observation result=MatchVision.inspect(image.getRGB(0,0,854,480,null,0,854));
            if (result==null || result.mode!=expected[i]) throw new AssertionError("wrong detection on image " + i);
        }
        System.out.println("Vision tests passed; reference images checked: " + args.length);
    }
}

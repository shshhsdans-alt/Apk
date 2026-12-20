package com.fcautoplay;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Supply the user's attack and defense screenshots as command-line arguments. */
public final class A12ScreenshotTest {
    private static void expect(boolean value,String message) { if (!value) throw new AssertionError(message); }
    private static int[] normalize(BufferedImage im) {
        int[] result=new int[854*480];
        for (int y=0;y<427;y++) for (int x=0;x<854;x++)
            result[y*854+x]=im.getRGB(x*im.getWidth()/854,y*im.getHeight()/427);
        return result;
    }
    private static void within(float x,float y,int cx,int cy,int radius) {
        double dx=x*1600-cx,dy=y*720-cy;
        expect(dx*dx+dy*dy<=radius*radius,"touch outside pictured control");
    }
    public static void main(String[] args) throws Exception {
        within(AttackControls.STICK_X,AttackControls.STICK_Y,266,485,30);
        AttackControls.Point shoot=AttackControls.button(AttackPolicy.Action.SHOOT);
        AttackControls.Point pass=AttackControls.button(AttackPolicy.Action.PASS);
        AttackControls.Point sprint=AttackControls.button(AttackPolicy.Action.SPRINT);
        within(shoot.x,shoot.y,1464,422,25);
        within(pass.x,pass.y,1254,634,25);
        within(sprint.x,sprint.y,1450,620,25);
        if (args.length!=0 && args.length!=2) throw new AssertionError("provide attack and defense screenshots");
        if (args.length==2) {
            int[] attack=normalize(ImageIO.read(new File(args[0]))), defense=normalize(ImageIO.read(new File(args[1])));
            MatchVision.Observation a=MatchVision.inspect(attack),d=MatchVision.inspect(defense);
            expect(a!=null && a.mode==MatchVision.Mode.ATTACK,"attack mode not recognized");
            System.out.println("Trained steering on supplied attack view: " +
                    (SteeringModel.predict(attack,a.playerX,a.playerY,true)==null ? "fallback" : "active"));
            expect(d!=null && d.mode==MatchVision.Mode.DEFENSE,"defense mode not recognized");
            expect(Math.abs(a.playerX-349f/854)<.01 && Math.abs(a.playerY-169f/480)<.01,"attack marker");
            expect(Math.abs(d.playerX-334f/854)<.01 && Math.abs(d.playerY-133f/480)<.01,"defense marker");
            expect(AttackVision.shootingRange(attack,a.playerX,a.playerY,true),"visible penalty area");
            expect(!AttackVision.shootingRange(attack,a.playerX,a.playerY,false),"do not target the wrong goal");
            int[] mirrored=new int[attack.length];
            for (int y=0;y<480;y++) for (int x=0;x<854;x++) mirrored[y*854+x]=attack[y*854+(853-x)];
            expect(AttackVision.shootingRange(mirrored,(853f-a.playerX*854)/854,a.playerY,false),"mirrored penalty area");
            expect(!AttackVision.shootingRange(defense,d.playerX,d.playerY,true),"midfield must not be considered scoring range");
        }
        System.out.println("A12 layout checks passed; screenshots checked: " + args.length);
    }
}

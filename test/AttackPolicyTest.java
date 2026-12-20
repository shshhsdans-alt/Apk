package com.fcautoplay;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public final class AttackPolicyTest {
    private static void expect(boolean ok,String message) { if (!ok) throw new AssertionError(message); }
    private static int[] makeBox(boolean right) {
        int[] frame=new int[854*480];
        java.util.Arrays.fill(frame,0xff478942);
        int x=right?410:443;
        for (int y=90;y<=330;y++) frame[y*854+x]=0xffd8edbd;
        for (int i=0;i<90;i++) {
            int tx=right?x+i:x-i;
            frame[90*854+tx]=0xffd8edbd;
            frame[330*854+tx]=0xffd8edbd;
        }
        return frame;
    }
    public static void main(String[] args) throws Exception {
        expect(AttackPolicy.decide(.4f,1,false).action==AttackPolicy.Action.SPRINT,"dribble");
        expect(AttackPolicy.decide(.4f,4,false).action==AttackPolicy.Action.PASS,"pass");
        expect(AttackPolicy.decide(.4f,3,true).action==AttackPolicy.Action.SHOOT,"shoot near goal");
        expect(AttackPolicy.decide(.4f,3,false).action!=AttackPolicy.Action.SHOOT,"no blind shot");
        expect(AttackPolicy.decide(.2f,1,false).vertical>0,"steer down toward center");
        expect(AttackPolicy.decide(.7f,1,false).vertical<0,"steer up toward center");
        expect(AttackVision.shootingRange(makeBox(true),320f/854,160f/480,true),"right penalty area");
        expect(AttackVision.shootingRange(makeBox(false),534f/854,160f/480,false),"left penalty area");
        expect(!AttackVision.shootingRange(makeBox(true),100f/854,160f/480,true),"distant area must not trigger shots");
        expect(!AttackVision.shootingRange(makeBox(true),320f/854,160f/480,false),"do not shoot toward own goal");
        expect(!AttackVision.shootingRange(new int[854*480],.7f,.4f,true),"screen position alone must not trigger shots");
        expect(!AttackVision.shootingRange(null,.7f,.4f,true),"missing image");
        if (args.length!=0 && args.length!=2) throw new AssertionError("provide midfield and penalty-area reference frames");
        if (args.length==2) {
            for (int i=0;i<2;i++) {
                BufferedImage image=ImageIO.read(new File(args[i]));
                int[] pixels=image.getRGB(0,0,854,480,null,0,854);
                MatchVision.Observation obs=MatchVision.inspect(pixels);
                expect(obs!=null && obs.mode==MatchVision.Mode.ATTACK,"visible attack marker " + i);
                expect(AttackVision.shootingRange(pixels,obs.playerX,obs.playerY,true)==(i==1),"match reference " + i);
            }
        }
        System.out.println("Attack policy tests passed; reference images checked: " + args.length);
    }
}

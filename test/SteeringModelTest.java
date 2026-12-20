package com.fcautoplay;

import java.io.File;
import javax.imageio.ImageIO;

public final class SteeringModelTest {
    private static void expect(boolean ok,String message) { if (!ok) throw new AssertionError(message); }
    public static void main(String[] args) throws Exception {
        int[] blank=new int[854*480];
        expect(SteeringModel.predict(null,.5f,.5f,true)==null,"missing frame");
        expect(SteeringModel.predict(new int[5],.5f,.5f,true)==null,"wrong frame size");
        expect(SteeringModel.predict(blank,.5f,.5f,true)==null,"out-of-distribution image");
        expect(SteeringModel.predict(blank,.5f,.5f,false)==null,"leftward play uses fallback");
        expect(SteeringModel.predict(blank,Float.NaN,.5f,true)==null,"invalid marker");
        if (args.length!=0 && args.length!=3) throw new AssertionError("provide three reference frames");
        if (args.length==2) {
            float[][] expected={{.78514485f,-.09543986f},{.26240268f,.66600207f},{.22665400f,.62366549f}};
            for (int i=0;i<args.length;i++) {
                var image=ImageIO.read(new File(args[i]));
                int[] p=image.getRGB(0,0,854,480,null,0,854);
                var marker=MatchVision.inspect(p);
                expect(marker!=null,"marker missing in reference image " + i);
                var motion=SteeringModel.predict(p,marker.playerX,marker.playerY,true);
                expect(motion!=null,"reference frame rejected " + i);
                expect(Math.abs(motion.x-expected[i][0])<.01f && Math.abs(motion.y-expected[i][1])<.01f,
                        "model does not match training pipeline at " + i + ": " + motion.x+", "+motion.y);
            }
        }
        System.out.println("Steering model tests passed; reference images checked: " + args.length);
    }
}

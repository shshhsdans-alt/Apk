package com.fcautoplay;

/** Experimental imitation of the visible joystick only; null means use the existing policy. */
public final class SteeringModel {
    private static final int WIDTH=854, HEIGHT=480;
    public static final class Motion {
        public final float x,y;
        Motion(float x,float y) { this.x=x; this.y=y; }
    }

    public static Motion predict(int[] pixels, float playerX, float playerY, boolean attackRight) {
        if (!attackRight || pixels==null || pixels.length!=WIDTH*HEIGHT ||
                !valid(playerX) || !valid(playerY)) return null;
        double outputX=SteeringWeights.BIAS[0], outputY=SteeringWeights.BIAS[1];
        double[] channelSum=new double[3];
        int index=0;
        // Equivalent to OpenCV INTER_AREA on the 505 x 325 gameplay crop.
        for (int row=0;row<9;row++) {
            double y0=55+row*325.0/9, y1=55+(row+1)*325.0/9;
            for (int col=0;col<16;col++) {
                double x0=170+col*505.0/16, x1=170+(col+1)*505.0/16;
                double[] sum=new double[3];
                for (int y=(int)y0;y<(int)Math.ceil(y1);y++) {
                    double wy=Math.min(y1,y+1)-Math.max(y0,y);
                    for (int x=(int)x0;x<(int)Math.ceil(x1);x++) {
                        double weight=wy*(Math.min(x1,x+1)-Math.max(x0,x));
                        int color=pixels[y*WIDTH+x];
                        sum[0]+=(color&255)*weight;
                        sum[1]+=((color>>8)&255)*weight;
                        sum[2]+=((color>>16)&255)*weight;
                    }
                }
                double area=(x1-x0)*(y1-y0);
                for (int channel=0;channel<3;channel++) {
                    double value=Math.floor(sum[channel]/area+0.5)/255.0;
                    channelSum[channel]+=value;
                    outputX+=value*SteeringWeights.X[index];
                    outputY+=value*SteeringWeights.Y[index];
                    index++;
                }
            }
        }
        for (int channel=0;channel<3;channel++) {
            double mean=channelSum[channel]/144;
            if (mean<SteeringWeights.LOWER_BGR[channel] || mean>SteeringWeights.UPPER_BGR[channel]) return null;
        }
        outputX+=playerX*SteeringWeights.X[index]; outputY+=playerX*SteeringWeights.Y[index++];
        outputX+=playerY*SteeringWeights.X[index]; outputY+=playerY*SteeringWeights.Y[index];
        if (Double.isNaN(outputX) || Double.isInfinite(outputX) || Double.isNaN(outputY) || Double.isInfinite(outputY)) return null;
        return new Motion(clamp(outputX),clamp(outputY));
    }
    private static boolean valid(float value) { return !Float.isNaN(value) && value>=0 && value<=1; }
    private static float clamp(double value) { return (float)Math.max(-1,Math.min(1,value)); }
    private SteeringModel() {}
}

package vn.arrowhelper;
import javax.imageio.ImageIO;import java.io.File;import java.awt.image.BufferedImage;
public class VisionTest {public static void main(String[] args)throws Exception {BufferedImage im=ImageIO.read(new File(args[0]));int w=im.getWidth(),h=im.getHeight();Solver.Result r=Solver.analyze(im.getRGB(0,0,w,h,null,0,w),w,h,.20,.87);System.out.println("Components="+r.components+" heads="+r.heads+" safe="+r.safe);if(r.heads.size()!=5||r.safe.size()!=1||Math.abs(r.safe.get(0).x-82)>5||r.safe.get(0).dy!=-1)throw new AssertionError("Sample recognition failed");}}

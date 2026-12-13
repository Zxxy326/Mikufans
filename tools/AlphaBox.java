import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
public class AlphaBox {
  public static void main(String[] a) throws Exception {
    for (String p : a) {
      BufferedImage i = ImageIO.read(new File(p));
      int minX=i.getWidth(), minY=i.getHeight(), maxX=-1, maxY=-1;
      for (int y=0;y<i.getHeight();y++) for (int x=0;x<i.getWidth();x++) {
        int alpha=(i.getRGB(x,y)>>>24);
        if (alpha>16) { if(x<minX)minX=x; if(y<minY)minY=y; if(x>maxX)maxX=x; if(y>maxY)maxY=y; }
      }
      System.out.println(p.substring(p.lastIndexOf('/')+1) + " size=" + i.getWidth() + "x" + i.getHeight()
        + " bbox=[" + minX + "," + minY + "," + maxX + "," + maxY + "]"
        + " w=" + (maxX-minX+1) + " h=" + (maxY-minY+1)
        + " margins L/R/T/B=" + minX + "/" + (i.getWidth()-1-maxX) + "/" + minY + "/" + (i.getHeight()-1-maxY));
    }
  }
}

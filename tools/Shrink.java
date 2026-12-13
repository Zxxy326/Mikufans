import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
public class Shrink {
  public static void main(String[] a) throws Exception {
    BufferedImage s = ImageIO.read(new File(a[0]));
    int w = Integer.parseInt(a[2]);
    int h = Math.round(s.getHeight() * w / (float) s.getWidth());
    BufferedImage o = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = o.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    g.drawImage(s, 0, 0, w, h, null);
    g.dispose();
    ImageIO.write(o, "png", new File(a[1]));
  }
}

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
public class IconGrid {
  public static void main(String[] a) throws Exception {
    File dir=new File(a[0]);
    String[] files={"icon-A-plain.png","ye/icon-A-plain.png","icon-D-duo.png"};
    String[] labels={"A 卖萌（22娘）","B 比耶（22娘）","C 双人（22娘+33娘）"};
    int cell=260,pad=24,labelH=34;
    BufferedImage out=new BufferedImage(cell*3+pad*4, cell+labelH+pad*2, BufferedImage.TYPE_INT_RGB);
    Graphics2D g=out.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
    g.setColor(new Color(0xF4,0xF4,0xF7)); g.fillRect(0,0,out.getWidth(),out.getHeight());
    g.setFont(cjk(15));
    for(int i=0;i<files.length;i++){
      int x=pad+i*(cell+pad), y=pad;
      BufferedImage im=ImageIO.read(new File(dir,files[i]));
      BufferedImage s=new BufferedImage(cell,cell,BufferedImage.TYPE_INT_ARGB);
      Graphics2D g2=s.createGraphics();
      g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
      g2.drawImage(im,0,0,cell,cell,null); g2.dispose();
      g.drawImage(s,x,y,null);
      g.setColor(new Color(0x33,0x33,0x33));
      g.drawString(labels[i], x+6, y+cell+24);
    }
    g.dispose();
    ImageIO.write(out,"png",new File(a[1]));
  }
  static Font cjk(int size){ try{ return Font.createFont(Font.TRUETYPE_FONT,new File("C:/Windows/Fonts/msyh.ttc")).deriveFont((float)size);}catch(Exception e){return new Font("Dialog",Font.PLAIN,size);} }
}

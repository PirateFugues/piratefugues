package tpf.pag;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import ch.alpine.tensor.ext.Cache;
import eng.enc.ScoreIO;
import eng.scr.Score;

public class PagesContainer {
  private static final Cache<File, PagesContainer> CACHE = Cache.of(PagesContainer::new, 4);

  public static PagesContainer get(File folder) {
    return CACHE.apply(folder);
  }

  // ---
  public final File folder;
  public final List<BufferedImage> images = new ArrayList<>();
  public int page = 0;

  private PagesContainer(File folder) {
    this.folder = folder;
    System.out.println("load container " + folder);
    int count = 1;
    BufferedImage canvas = new BufferedImage(1000, 1000, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = canvas.createGraphics();
    while (true) {
      File file = new File(folder, "score-page" + count + ".png");
      if (file.isFile()) {
        try {
          BufferedImage bufferedImage = ImageIO.read(file);
          graphics.drawImage(bufferedImage, 0, 0, null);
          images.add(bufferedImage);
        } catch (IOException exception) {
          exception.printStackTrace();
        }
        ++count;
      } else
        break;
    }
    graphics.dispose();
  }

  public BufferedImage getImage() {
    return images.get(page);
  }

  public Score loadScore() {
    return ScoreIO.read(new File(folder, "score.nvm"));
  }

  public boolean setPage(int _page) {
    if (0 <= _page && _page < images.size()) {
      boolean changed = page != _page;
      page = _page;
      return changed;
    }
    return false;
  }

  public boolean decr() {
    return setPage(page - 1);
  }

  public boolean incr() {
    return setPage(page + 1);
  }
}

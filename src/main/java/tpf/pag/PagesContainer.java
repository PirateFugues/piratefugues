package tpf.pag;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import eng.enc.ScoreIO;
import eng.scr.Score;

public class PagesContainer {
  public final File folder;
  public final List<BufferedImage> images = new ArrayList<>();
//  public final Score score;
  public int page = 0;

  public PagesContainer(File folder) {
    this.folder=folder;
    int count = 1;
    while (true) {
      File file = new File(folder, "score-page" + count + ".png");
      if (file.isFile()) {
        try {
          images.add(ImageIO.read(file));
        } catch (IOException e) {
          e.printStackTrace();
        }
        ++count;
      } else
        break;
    }
    
  }

  public BufferedImage getImage() {
    return images.get(page);
  }
  
  public Score getScore() {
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

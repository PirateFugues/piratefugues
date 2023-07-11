package tpf.pag;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import ch.alpine.tensor.ext.FileNameJoin;
import eng.enc.ScoreIO;
import eng.scr.Score;
import tpf.cfg.LocalStatic;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;

/* package */ enum Pages {
  ;
  private static File folder(Tag tag) {
    File root = LocalStatic.getBranch("pages");
    return FileNameJoin.of(root, tag.musedata.get1stPart(), tag.musedata.get2ndPart(), tag.title);
  }

  public static File imageFile(Tag tag, int page) {
    File folder = Pages.folder(tag);
    return new File(folder, "score-page" + (page + 1) + ".png");
  }

  public static BufferedImage image(Tag tag, int page) {
    try {
      return ImageIO.read(imageFile(tag, page));
    } catch (IOException e) {
      e.printStackTrace();
    }
    return null;
  }

  public static void main(String[] args) {
    Musedata musedata = Musedatas.of("Bach_ViolinKeyboardSonatas");
    for (Tag tag : musedata.getTagList()) {
      File folder = folder(tag);
      folder.mkdirs();
      if (new File(folder, "score-page1.png").isFile()) {
        System.out.println("skip " + tag);
      } else {
        System.out.println(folder.isDirectory());
        Score score = TagIO.read(tag);
        score.text.clear();
        ScoreIO.write(new File(folder, "score.png"), score);
      }
    }
  }
}

package tpf;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import ch.alpine.tensor.ext.FileNameJoin;
import eng.Clef;
import eng.Voice;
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
    return FileNameJoin.of(root, tag.toString());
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

  public static void export(Tag tag) {
    Score score = TagIO.read(tag);
    for (Voice voice : score.voices) {
      switch (voice.clef) {
      case SOPRANINO:
      case FRENCH:
      case TREBLE:
      case SOPRANO:
      case MEZZOSOPRANO:
      case ALTO:
        voice.clef = Clef.TREBLE;
        break;
      case TENOR:
      case BARITONE:
      case BASS:
      case SUBBASS:
      case WOOFER:
        voice.clef = Clef.BASS;
        break;
      // default:
      }
    }
    score.text.clear();
    File folder = folder(tag);
    folder.mkdir();
    if (new File(folder, "score-page1.png").isFile()) {
      System.out.println("skip");
    } else {
      ScoreIO.write(new File(folder, "score.png"), score);
      ScoreIO.write(new File(folder, "score.nvm"), score);
    }
  }

  public static void main(String[] args) {
    {
      Musedata musedata = Musedatas.of("Bach_ViolinKeyboardSonatas");
      export(Tag.from(musedata, "bwv1014_2"));
      export(Tag.from(musedata, "bwv1014_3"));
      export(Tag.from(musedata, "bwv1014_4"));
      export(Tag.from(musedata, "bwv1015_2"));
      export(Tag.from(musedata, "bwv1015_3"));
      export(Tag.from(musedata, "bwv1017_3"));
      export(Tag.from(musedata, "bwv1018_1"));
      export(Tag.from(musedata, "bwv1018_3"));
      export(Tag.from(musedata, "bwv1019_1"));
    }
    // break;
    // }
    {
      Musedata musedata = Musedatas.of("Bach_LittleOrganBook");
      export(Tag.from(musedata, "bwv0600"));
    }
    {
      Musedata musedata = Musedatas.of("Bach_WellTemperedClavier1");
      export(Tag.from(musedata, "bwv0846_1"));
    }
    {
      Musedata musedata = Musedatas.of("Bach_Cantatas");
      export(Tag.from(musedata, "bwv0208_09"));
    }
    {
      Musedata musedata = Musedatas.of("Bach_FluteKeyboardSonatas");
      export(Tag.from(musedata, "bwv1031_1"));
      export(Tag.from(musedata, "bwv1031_2"));
      export(Tag.from(musedata, "bwv1031_3"));
    }
    {
      Musedata musedata = Musedatas.of("Hakenberg_Released");
      export(Tag.from(musedata, "bwv1051_01_clone"));
    }
    // for (Tag tag : musedata.getTagList().subList(0, 10)) {
    // File folder = folder(tag);
    // folder.mkdirs();
    // if (new File(folder, "score-page1.png").isFile()) {
    // System.out.println("skip " + tag);
    // } else {
    // System.out.println(folder.isDirectory());
    // Score score = TagIO.read(tag);
    // score.text.clear();
    // ScoreIO.write(new File(folder, "score.png"), score);
    // }
    // }
    // break;
    // }
    //
    // }
  }
}

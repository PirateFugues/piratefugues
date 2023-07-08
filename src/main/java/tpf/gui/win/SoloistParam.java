package tpf.gui.win;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

import javax.imageio.ImageIO;

import ch.alpine.bridge.ref.ann.FieldFuse;
import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import usr.dat.Pages;

@ReflectionMarker
public class SoloistParam {
  public String composer = "Bach";
  public String book = "ViolinKeyboardSonatas";
  @FieldSelectionCallback("piece")
  public String piece = "bwv1014_2";
  @FieldFuse
  public Boolean page_prev = false;
  @FieldFuse
  public Boolean page_next = false;
  @FieldFuse
  public Boolean close = false;

  public List<String> piece() {
    Musedata musedata = Musedatas.of(composer + "_" + book);
    return Objects.isNull(musedata) //
        ? List.of()
        : musedata.getTagList().stream().map(Tag::title).toList();
  }

  public Musedata musedata() {
    return Musedatas.of(composer + "_" + book);
  }

  public Tag tag() {
    return Tag.from(musedata(), piece);
  }

  public File imageFile(int page) {
    File folder = Pages.folder(tag());
    return new File(folder, "score-page" + (page + 1) + ".png");
  }

  public BufferedImage image(int page) {
    try {
      return ImageIO.read(imageFile(page));
    } catch (IOException e) {
      e.printStackTrace();
    }
    return null;
  }
}

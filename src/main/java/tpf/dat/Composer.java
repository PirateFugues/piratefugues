// code by jph
package tpf.dat;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

import ch.alpine.tensor.img.ImageResize;
import eng.gui.ComponentFactory;
import sys.Filename;
import sys.Filenames;
import tmp.Manager;

/** composer gives a complete partition of Musedata */
public final class Composer {
  public final File directory;
  private String fullname;
  private ImageIcon imageIcon = ComponentFactory.ICON_NULL;
  private final List<Musedata> list;

  public final String getName() {
    return directory.getName();
  }

  @Override
  public String toString() {
    return getName();
  }

  public String getFullname() {
    return fullname;
  }

  public ImageIcon getImageIcon() {
    return imageIcon;
  }

  /** unmodifiable */
  public List<Musedata> getList() {
    return list;
  }

  Composer(File directory) {
    this.directory = directory;
    {
      fullname = directory.getName();
      File file = new File(directory, "source.properties");
      if (file.isFile()) {
        Manager manager = new Manager(file);
        fullname = manager.getString("fullname", fullname);
      }
    }
    imageIcon = ComponentFactory.ICON_NULL;
    for (Filename filename : Filenames.listFiles(directory, Arrays.asList("jpg", "png")))
      if (filename.title().startsWith("icon.")) {
        try {
          BufferedImage bufferedImage = ImageIO.read(filename.file());
          bufferedImage = ImageResize.of(bufferedImage, 16, 16);
          imageIcon = new ImageIcon(bufferedImage);
          break;
        } catch (Exception exception) {
          exception.printStackTrace();
        }
      }
    list = Collections.unmodifiableList(Musedatas.allValues().stream() //
        .filter(musedata -> musedata.directory.getParentFile().equals(directory)) //
        .collect(Collectors.toList()));
  }
}

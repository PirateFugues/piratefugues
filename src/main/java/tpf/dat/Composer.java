// code by jph
package tpf.dat;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

import ch.alpine.tensor.ext.PathName;
import ch.alpine.tensor.img.ImageResize;
import sys.dat.Manager;
import sys.io.FileUtils;
import tpf.gui.ComponentFactory;

/** composer gives a complete partition of Musedata */
public final class Composer {
  public final File directory;
  private String fullname;
  private ImageIcon imageIcon = ComponentFactory.ICON_NULL;
  private final List<Musedata> list;

  Composer(File directory) {
    this.directory = directory;
    {
      fullname = directory.getName();
      File file = new File(directory, "source.properties");
      if (file.isFile()) {
        Manager manager = new Manager(file.toPath());
        fullname = manager.getString("fullname", fullname);
      }
    }
    imageIcon = ComponentFactory.ICON_NULL;
    for (Path filename : FileUtils.listFiles(directory.toPath(), "jpg", "png")) {
      PathName pathName = PathName.of(filename);
      if (pathName.title().startsWith("icon.")) {
        try {
          BufferedImage bufferedImage = ImageIO.read(filename.toFile());
          bufferedImage = ImageResize.DEGREE_3.of(bufferedImage, 16, 16);
          imageIcon = new ImageIcon(bufferedImage);
          break;
        } catch (Exception exception) {
          exception.printStackTrace();
        }
      }
    }
    list = Collections.unmodifiableList(Musedatas.allValues().stream() //
        .filter(musedata -> musedata.directory.getParentFile().equals(directory)) //
        .collect(Collectors.toList()));
  }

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
}

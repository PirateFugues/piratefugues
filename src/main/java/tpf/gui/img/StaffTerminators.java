// code by jph
package tpf.gui.img;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import sys.Filename;
import sys.Filenames;
import tpf.cfg.LocalStatic;

public class StaffTerminators {
  private static final Map<String, StaffTerminator> MAP = new LinkedHashMap<>();
  static {
    put(StaffTerminator.default_instance);
    File root = LocalStatic.getBranch("terminators");
    for (Filename filename : Filenames.listFiles(root, Arrays.asList("png"))) {
      try {
        BufferedImage bufferedImage = ImageIO.read(filename.file());
        StaffTerminator staffTerminator = new StaffTerminator(filename.title(), bufferedImage);
        put(staffTerminator);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    }
  }

  private static void put(StaffTerminator staffTerminator) {
    String string = staffTerminator.toString();
    if (!MAP.containsKey(string))
      MAP.put(string, staffTerminator);
  }

  public static List<StaffTerminator> allValues() {
    return new ArrayList<>(MAP.values());
  }

  public static StaffTerminator getDefault() {
    return allValues().get(0);
  }

  public static StaffTerminator valueOfSafe(String string) {
    return MAP.containsKey(string) ? MAP.get(string) : getDefault();
  }
}

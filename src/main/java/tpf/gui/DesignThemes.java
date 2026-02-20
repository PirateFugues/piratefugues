// code by jph
package tpf.gui;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import ch.alpine.bridge.ref.util.ObjectProperties;
import ch.alpine.tensor.ext.PathName;
import sys.io.FileUtils;
import tpf.cfg.LocalStatic;

public class DesignThemes {
  private static File root = LocalStatic.INSTANCE.getBranch("designthemes");

  public static List<DesignTheme> values() {
    List<DesignTheme> list = new ArrayList<>();
    for (Path path : FileUtils.listFiles(root.toPath(), "xml")) {
      PathName filename = PathName.of(path);
      DesignTheme designTheme = load(filename.title());
      if (designTheme != null)
        list.add(designTheme);
    }
    return list;
  }

  private static File getFile(String string) {
    return new File(root, string + ".xml");
  }

  private static DesignTheme load(String string) {
    DesignTheme designTheme = new DesignTheme();
    try {
      ObjectProperties.load(designTheme, getFile(string).toPath());
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    return designTheme;
  }

  public static void write(DesignTheme designTheme) {
    try {
      ObjectProperties.save(designTheme, getFile(designTheme.string).toPath());
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static File delete(DesignTheme designTheme) {
    File myFile = getFile(designTheme.string);
    System.out.println("deleting file " + myFile);
    myFile.delete();
    return myFile;
  }
}

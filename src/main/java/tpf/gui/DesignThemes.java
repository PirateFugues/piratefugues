// code by jph
package tpf.gui;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import ch.alpine.bridge.ref.util.ObjectProperties;

// import javax.xml.bind.JAXB;

import sys.Filename;
import sys.Filenames;
import tpf.Local;
import tpf.LocalItem;

public class DesignThemes {
  private static File root = Local.getInstance().getBranch(LocalItem.USER, "designthemes");

  public static List<DesignTheme> values() {
    List<DesignTheme> list = new ArrayList<>();
    for (Filename filename : Filenames.listFiles(root, Arrays.asList("xml"))) {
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
      ObjectProperties.load(designTheme, getFile(string));
      // return JAXB.unmarshal(, DesignTheme.class);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    return designTheme;
  }

  public static void write(DesignTheme designTheme) {
    try {
      ObjectProperties.save(designTheme, getFile(designTheme.string));
    } catch (IOException e) {
      e.printStackTrace();
    }
    // JAXB.marshal(designTheme, getFile(designTheme.string));
  }

  public static File delete(DesignTheme designTheme) {
    File myFile = getFile(designTheme.string);
    System.out.println("deleting file " + myFile);
    myFile.delete();
    return myFile;
  }
}

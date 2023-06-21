// code by jph
package tpf.cfg;

import java.io.File;

import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.tensor.ext.HomeDirectory;
import tpf.ThePirateFugues;

public enum LocalStatic {
  ;
  private static enum LazyHolder {
    INSTANCE;

    public final File userdocs = HomeDirectory.Documents(ThePirateFugues.class.getSimpleName());
    public final ResourceLocator resourceLocator = new ResourceLocator(new File(userdocs, "properties"));

    private LazyHolder() {
      userdocs.mkdir();
    }
  }

  public static File getBranch(String string) {
    File file = new File(LazyHolder.INSTANCE.userdocs, string);
    file.mkdir();
    return file;
  }
  
  public static ResourceLocator resourceLocator() {
    return LazyHolder.INSTANCE.resourceLocator;
  }

  public static String getCredits() {
    return "code by jph, artwork and sound by mm, 2003\u20132016\u20132023";
  }

  public static String getLink() {
    return "http://djtascha.de/the-pirate-fugues/";
  }
}

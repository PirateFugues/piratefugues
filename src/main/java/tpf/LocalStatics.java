// code by jph
package tpf;

import java.io.File;

import ch.alpine.tensor.ext.HomeDirectory;

public enum LocalStatics {
  ;
  public static String getCredits() {
    return "code by jph, artwork and sound by mm, 2003\u20132016\u20132023";
  }

  public static String getLink() {
    return "http://djtascha.de/the-pirate-fugues/";
  }

  static File user_home_documents_tpf() {
    File file = HomeDirectory.Documents(ThePirateFugues.class.getSimpleName());
    file.mkdir();
    return file;
  }
}

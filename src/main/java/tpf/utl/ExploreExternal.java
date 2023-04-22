// code by jph
package tpf.utl;

import java.io.File;

import tpf.gui.GlobalSwitch;

public class ExploreExternal {
  /** prevents folders to open multiple times */
  // public static Set<File> openSet = new HashSet<>();
  /** @param myFile */
  public static void navigateTo(final File myFile) {
    if (myFile != null)
      GlobalSwitch.navigateTo(myFile);
  }
}

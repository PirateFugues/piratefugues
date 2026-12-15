// code by jph
package sys;

import java.io.File;

import ch.alpine.tensor.Throw;
import ch.alpine.tensor.ext.HomeDirectory;

class DesktopHelperDemo {
  static void main() {
    File file = HomeDirectory.Database.resolve("500_english.vector").toFile();
    Throw.unless(file.isFile());
    DesktopHelper.open(HomeDirectory.Ephemeral.resolve(""));
  }
}

// code by jph
package sys;

import java.io.File;

import ch.alpine.extern.HomeDirectory;
import ch.alpine.tensor.Throw;

class DesktopHelperDemo {
  static void main() {
    File file = HomeDirectory.Database.resolve("500_english.vector").toFile();
    Throw.unless(file.isFile());
    DesktopHelper.open(HomeDirectory.Ephemeral.resolve(""));
  }
}

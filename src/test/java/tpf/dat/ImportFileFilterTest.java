// code by jph
package tpf.dat;

import java.io.File;
import java.util.EnumMap;

import ch.alpine.tensor.ext.HomeDirectory;
import junit.framework.TestCase;
import tpf.enc.Encoding;

public class ImportFileFilterTest extends TestCase {
  private static final EnumMap<Encoding, Integer> MAP = new EnumMap<>(Encoding.class);

  private static void visit(File file) {
    if (ImportFileFilter.static_accept(file)) {
      Encoding encoding = ImportFileFilter.getEncoding(file);
      MAP.put(encoding, MAP.containsKey(encoding) ? MAP.get(encoding) + 1 : 1);
    } else //
    if (file.isDirectory())
      for (File f : file.listFiles())
        visit(f);
  }

  public void testSimple() {
    File root = HomeDirectory.file("ThePirateFugues/Database");
    visit(root);
    System.out.println(MAP);
    System.out.println(new File("").getAbsoluteFile());
  }
}

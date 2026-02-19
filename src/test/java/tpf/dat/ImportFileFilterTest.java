// code by jph
package tpf.dat;

import java.io.File;
import java.util.EnumMap;

import org.junit.jupiter.api.Test;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.Encodings;
import ch.alpine.sonata.enc.ImportFileFilter;
import ch.alpine.tensor.ext.HomeDirectory;

class ImportFileFilterTest {
  private static final EnumMap<Encoding, Integer> MAP = new EnumMap<>(Encoding.class);

  private static void visit(File file) {
    if (new ImportFileFilter().accept(file)) {
      Encoding encoding = Encodings.INSTANCE.getEncoding(file.toPath()).orElseThrow();
      MAP.put(encoding, MAP.containsKey(encoding) ? MAP.get(encoding) + 1 : 1);
    } else //
    if (file.isDirectory())
      for (File f : file.listFiles())
        visit(f);
  }

  @Test
  void testSimple() {
    File root = HomeDirectory.Database.resolve("ThePirateFugues").toFile();
    visit(root);
    System.out.println(MAP);
    System.out.println(new File("").getAbsoluteFile());
  }
}

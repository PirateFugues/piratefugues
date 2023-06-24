// code by jph
package usr.dat.sum;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** <pre>
 * StageArchive myStageArchive = new StageArchive(zip);
 * myStageArchive.extract(dir, s -> "hwv063_" + s);
 * </pre> */
class StageArchive {
  public final File zipFile;
  private int drop = 0;
  private final Map<String, Set<Boolean>> map = new HashMap<>();

  StageArchive(File file) throws Exception {
    zipFile = file;
    Set<String> set = new HashSet<>();
    try (ZipInputStream zipInputStream = new ZipInputStream(new FileInputStream(zipFile))) {
      ZipEntry zipEntry;
      while ((zipEntry = zipInputStream.getNextEntry()) != null)
        if (!zipEntry.isDirectory()) {
          String myString = zipEntry.getName();
          String[] mySplit = myString.split("/");
          set.add(mySplit[1]);
          // ---
          if (mySplit.length == 3) {
            String key = mySplit[0] + "/" + mySplit[1];
            if (!map.containsKey(key))
              map.put(key, new HashSet<>());
            map.get(key).add(mySplit[2].startsWith("s"));
          }
        }
    }
    if (1 < set.size()) {
      while (true) {
        String prefix = set.iterator().next().substring(0, drop + 1);
        if (set.stream().filter(myString -> !myString.startsWith(prefix)).count() != 0)
          break;
        ++drop;
      }
    }
  }

  public void extract(File root, Function<String, String> function) throws Exception {
    try (ZipInputStream zipInputStream = new ZipInputStream(new FileInputStream(zipFile))) {
      ZipEntry zipEntry;
      byte[] myByte = new byte[2048];
      while ((zipEntry = zipInputStream.getNextEntry()) != null)
        if (!zipEntry.isDirectory()) {
          String string = zipEntry.getName();
          String[] split = string.split("/");
          String format = split[0].substring(5);
          File myDir = new File(root, function.apply(split[1].substring(drop)) + ".st" + format);
          myDir.mkdir();
          // ---
          String key = split[0] + "/" + split[1];
          // myMap.get(key).stream().reduce(Boolean::logicalAnd); // not sure
          boolean keep = 0 < map.get(key).stream() //
              .filter(myBoolean -> !myBoolean) //
              .count(); // TODO TPF only tested once
          // ---
          String mySuffix = split[2].substring(keep ? 0 : 1);
          File myFile = new File(myDir, mySuffix);
          // System.out.println(myFile);
          try (FileOutputStream fileOutputStream = new FileOutputStream(myFile)) {
            int numel;
            while ((numel = zipInputStream.read(myByte)) > 0)
              fileOutputStream.write(myByte, 0, numel);
          }
        }
    }
  }
}

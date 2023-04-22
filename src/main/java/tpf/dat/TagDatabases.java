// code by jph
package tpf.dat;

import java.util.Arrays;
import java.util.List;

import tpf.enc.Encoding;
import tpf.eng.mus.Score;

public class TagDatabases {
  public static List<TagDatabase> values() {
    return Arrays.asList( //
        TempoDatabase.getInstance(), //
        KeyModeDatabase.INSTANCE, //
        DiatonicDatabase.getInstance() //
    );
  }

  public static void report(Encoding encoding, Score score) {
    for (TagDatabase tagDatabase : values())
      tagDatabase.softFail(encoding, score);
  }

  public static void report(Tag tag, Score score) {
    for (TagDatabase tagDatabase : values())
      tagDatabase.softManifest(tag, score);
  }
}

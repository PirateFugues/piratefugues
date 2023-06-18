// code by jph
package tpf.dat;

import java.util.Arrays;
import java.util.List;

import tpf.enc.Encoding;
import tpf.eng.mus.Score;

public enum TagDatabases {
  ;
  public static List<TagDatabase> all() {
    return Arrays.asList( //
        TempoDatabase.getInstance(), //
        KeyModeDatabase.INSTANCE, //
        DiatonicDatabase.getInstance() //
    );
  }

  public static void report(Encoding encoding, Score score) {
    for (TagDatabase tagDatabase : all())
      tagDatabase.softFail(encoding, score);
  }

  public static void report(Tag tag, Score score) {
    for (TagDatabase tagDatabase : all())
      tagDatabase.softManifest(tag, score);
  }
}

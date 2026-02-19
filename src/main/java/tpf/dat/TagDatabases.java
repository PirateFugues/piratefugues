// code by jph
package tpf.dat;

import java.util.List;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.scr.Score;

public enum TagDatabases {
  ;
  public static List<TagDatabase> all() {
    return List.of( //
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

// code by jph
package tpf.eng;

import java.util.Collection;
import java.util.stream.Stream;

/** the alternative name is Chroma */
public enum Natur {
  c,
  cd, //
  d,
  de, //
  e, //
  f,
  fg, //
  g,
  ga, //
  a,
  ab, //
  b, //
  ;

  // ---
  public Natur ascend(int delta) {
    return fromPitch(ordinal() + delta);
  }

  public static int mod12(int pitch) {
    return Math.floorMod(pitch, 12);
  }

  public static Natur fromPitch(int pitch) {
    return values()[mod12(pitch)];
  }

  /** @param collection
   * @return modifiable list */
  public static Stream<Natur> fromPitch(Collection<Integer> collection) {
    return collection.stream().map(Natur::fromPitch); //
  }
}

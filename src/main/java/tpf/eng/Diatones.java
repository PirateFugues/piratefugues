// code by jph
package tpf.eng;

public enum Diatones {
  ;
  public static Diatone fromIvory(int ivory) {
    return Diatone.values()[Math.floorMod(ivory, 7)];
  }

  // ---
  private static final Diatone[] TABLE = new Diatone[] { //
      Diatone.c, null, Diatone.d, null, Diatone.e, Diatone.f, null, Diatone.g, null, Diatone.a, null, Diatone.b };

  // TODO TPF function perhaps obsolete, since only used once and assumes that non-null is returned
  public static Diatone fromWhite(int white) {
    return TABLE[Math.floorMod(white, 12)];
  }
}

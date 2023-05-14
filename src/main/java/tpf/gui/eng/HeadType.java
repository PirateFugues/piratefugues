// code by jph
package tpf.gui.eng;

public enum HeadType {
  s2(true), // quarter and below
  s1(true), // semi
  s0(false), // whole
  sM1(false), // sM1
  ;

  // ---
  public final boolean hasStem; // design is questionable since for kievan no stem needs to be drawn

  private HeadType(boolean hasStem) {
    this.hasStem = hasStem;
  }

  // ---
  public static HeadType of(int ticks, int quarter) {
    if (ticks < quarter << 1) // *2
      return s2;
    else //
    if (ticks < quarter << 2) // *4
      return s1;
    else //
    if (ticks < quarter << 3) // *8
      return s0;
    // ---
    return sM1;
  }
}

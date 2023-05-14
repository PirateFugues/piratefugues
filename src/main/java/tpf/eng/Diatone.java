// code by jph
package tpf.eng;

/** match is ivory % 7 -> 0 1 2 3 4 5 6 */
// TODO TPF change to upper case
public enum Diatone {
  c(0), //
  d(2), //
  e(4), //
  f(5), //
  g(7), //
  a(9), //
  b(11), //
  ;

  // ---
  /** in the range 0, ..., 11 */
  private final int white;

  private Diatone(int white) {
    this.white = white;
  }

  public int white() {
    return white;
  }
}

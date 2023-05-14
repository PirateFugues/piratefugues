// code by jph
package tpf.eng;

public enum TriadType {
  MAJOR(12), //
  MINOR(12), //
  DIMINISHED(12), //
  MAJOR_SIXTH(12), //
  DIMINISHED_SEVENTH(3), //
  AUGMENTED(4), //
  ;

  private final int total;

  private TriadType(int total) {
    this.total = total;
  }

  public int total() {
    return total;
  }
}

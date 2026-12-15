// code by jph
package sys;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/Pause.html">Pause</a> */
public enum Pause {
  ;
  private static final int factor = 1_000_000;

  // TODO use Thread.sleep Duration
  public static void nanos(long nanos) {
    if (0 < nanos) {
      long millis = nanos / factor;
      nanos -= millis * factor;
      try {
        Thread.sleep(millis, (int) nanos);
      } catch (InterruptedException ie) {
        Thread.currentThread().interrupt();
      }
    }
  }
}

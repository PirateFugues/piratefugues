// code by jph
package tpf.syn.bld;

class ThreadSleep {
  private static final int factor = 1_000_000;

  public static void nanos(long nanos) {
    if (0 < nanos) {
      long millis = nanos / factor;
      nanos -= millis * factor;
      try {
        Thread.sleep(millis, (int) nanos);
      } catch (Exception myException) {
        myException.printStackTrace();
      }
    }
  }
}

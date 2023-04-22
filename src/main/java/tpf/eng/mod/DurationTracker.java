// code by jph
package tpf.eng.mod;

/** tracks/estimates duration of user interaction using a single function invocation */
@Deprecated
public class DurationTracker {
  private final long maxInterval;
  private boolean status = false;
  public long millis = 0;
  private long tic;

  /** @param maxInterval for capping */
  public DurationTracker(long maxInterval) {
    this.maxInterval = maxInterval;
  }

  public void markNow() {
    long toc = System.nanoTime();
    if (status) {
      long delta = (toc - tic) / 1_000_000;
      millis += Math.min(delta, maxInterval);
    }
    status = true;
    tic = toc;
  }
}

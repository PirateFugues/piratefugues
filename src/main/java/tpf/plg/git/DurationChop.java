// code by jph
package tpf.plg.git;

@Deprecated
public class DurationChop {
  public static DurationChop fromMillis(long millis) {
    return new DurationChop(millis * 1_000_000);
  }

  public static DurationChop fromNanos(long nanos) {
    return new DurationChop(nanos);
  }

  // ---
  private final long nanos;
  private final int nan;
  private final int mic;
  private final int mil;
  private final int sec;
  private final int min;
  private final int hrs;

  private DurationChop(long nanos) {
    this.nanos = nanos;
    nan = (int) (nanos % 1000L);
    nanos /= 1000;
    mic = (int) (nanos % 1000L);
    nanos /= 1000;
    mil = (int) (nanos % 1000);
    nanos /= 1000;
    // ---
    sec = (int) (nanos % 60);
    nanos /= 60;
    // ---
    min = (int) (nanos % 60);
    nanos /= 60;
    // ---
    hrs = (int) (nanos);
  }

  public String toHMS() {
    return String.format("%02d:%02d:%02d", hrs, min, sec);
  }

  public String toHMSM() {
    return String.format("%02d:%02d:%02d.%03d", hrs, min, sec, mil);
  }

  public String toSMM() {
    return String.format("%02d.%03d_%03d", sec, mil, mic);
  }

  public String toSM() {
    return String.format("%02d.%03d", sec, mil);
  }
}

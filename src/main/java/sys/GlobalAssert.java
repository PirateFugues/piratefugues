// code by jph
package sys;

public enum GlobalAssert {
  ;
  public static void of(boolean status) {
    assert status;
    if (!status)
      new Exception().printStackTrace();
  }
}

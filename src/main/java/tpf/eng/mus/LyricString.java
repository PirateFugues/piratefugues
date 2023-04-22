// code by jph
package tpf.eng.mus;

import tpf.gui.TicksRange;

public class LyricString {
  public final int pass;
  public TicksRange myTicksRange;
  public String myString = "";

  public LyricString(int pass) {
    this.pass = pass;
  }

  @Override
  public boolean equals(Object myObject) {
    LyricString myLyricString = (LyricString) myObject;
    boolean equals = pass == myLyricString.pass;
    equals &= myTicksRange.equals(myLyricString.myTicksRange);
    equals &= myString.equals(myLyricString.myString);
    return equals;
  }

  @Override
  public int hashCode() {
    return pass + myTicksRange.min + myString.hashCode();
  }
}

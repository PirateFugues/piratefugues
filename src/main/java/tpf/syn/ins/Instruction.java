// code by jph
package tpf.syn.ins;

import java.awt.Color;

public enum Instruction {
  NONE(null), //
  HOLD(new Color(10, 255, 10)), //
  REST(new Color(255, 10, 10)), //
  ;

  // ---
  public final Color color;
  public final String myChar;

  private Instruction(Color color) {
    this.color = color;
    myChar = toString().substring(0, 1).toLowerCase();
  }

  public Instruction increment(int delta) {
    Instruction[] instruction = values();
    return instruction[(ordinal() + instruction.length + delta) % instruction.length];
  }

  public boolean canInsertInteger() {
    return !equals(REST);
  }

  /** tower can implement both rest and hold at these places;
   * any non rest must be a hold
   * 
   * @return */
  public boolean insertedMustHold() {
    return equals(HOLD);
  }

  public Instruction max(Instruction instruction) {
    return 0 < compareTo(instruction) ? this : instruction;
  }
}

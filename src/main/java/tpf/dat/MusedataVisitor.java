// code by jph
package tpf.dat;

public interface MusedataVisitor {
  /** @param total number of scores */
  default void start(int total) {
    // empty by default
  }

  /** @param myMusedata */
  default void enter(Musedata musedata) {
    // empty by default
  }

  /** @param myTag visit */
  default void visit(Tag tag) {
    // empty by default
  }

  /** @param myMusedata */
  default void leave(Musedata musedata) {
    // empty by default
  }

  /**
   * 
   */
  default void finish() {
    // empty by default
  }
}

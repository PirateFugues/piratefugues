// code by jph
package tpf.dat;

/** function names are inspired by junit */
public interface MusedataVisitor {
  /** @param total number of scores */
  void beforeAll(int total);

  /** @param myMusedata */
  void beforeEach(Musedata musedata);

  /** @param tag visit */
  void visit(Tag tag);

  /** @param myMusedata */
  void afterEach(Musedata musedata);

  /**
   * 
   */
  void afterAll();
}

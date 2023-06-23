// code by jph
package tpf.dat;

public interface MusedataVisitor {
  /** @param total number of scores */
  void beforeAll(int total);

  /** @param myMusedata */
  void beforeEach(Musedata musedata);

  /** @param myTag visit */
  void visit(Tag tag);

  /** @param myMusedata */
  void afterEach(Musedata musedata);

  /**
   * 
   */
  void afterAll();
}

// code by jph
package tpf.dat;

public class BaseMusedataVisitor implements MusedataVisitor {
  @Override
  public void beforeAll(int total) {
    // deliberately empty
  }

  @Override
  public void beforeEach(Musedata musedata) {
    // deliberately empty
  }

  @Override
  public void visit(Tag tag) {
    // deliberately empty
  }

  @Override
  public void afterEach(Musedata musedata) {
    // deliberately empty
  }

  @Override
  public void afterAll() {
    // deliberately empty
  }
}

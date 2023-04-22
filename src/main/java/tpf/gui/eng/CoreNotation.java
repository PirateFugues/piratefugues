// code by jph
package tpf.gui.eng;

public final class CoreNotation extends AbstractNotation {
  public final static CoreNotation instance = new CoreNotation();

  private CoreNotation() {
  }

  @Override
  public AbstractRender supplyRender(RenderAttributes renderAttributes) {
    switch (renderAttributes.noteFlavor) {
    case MODERN:
      return new ModernRender();
    case MENSUR:
      return new MensurRender();
    }
    return null;
  }

  @Override
  public String toString() {
    return "Built-In";
  }
}

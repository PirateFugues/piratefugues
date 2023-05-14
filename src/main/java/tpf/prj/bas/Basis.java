// code by jph
package tpf.prj.bas;

import java.util.function.Supplier;

enum Basis {
  Order0Raw(() -> new Order0RawBase()), //
  Order1Div(() -> new Order1DivBase()), //
  Tracking(() -> new TrackingBase()), //
  Momentum(() -> new MomentumBase()), //
  ;

  private final Supplier<ProjectionBase> supplier;

  private Basis(Supplier<ProjectionBase> supplier) {
    this.supplier = supplier;
  }

  public ProjectionBase createProjectionBase() {
    return supplier.get();
  }
}

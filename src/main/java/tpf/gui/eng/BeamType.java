// code by jph
package tpf.gui.eng;

import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
public enum BeamType {
  LINEAR, //
  BEZIER, //
  SINGLE, //
  ; //
  // ---

  public AbstractBeam supplyBeam(AbstractRender abstractRender, RenderAttributes renderAttributes) {
    switch (this) {
    case LINEAR:
      return new LinearBeam(abstractRender, renderAttributes);
    case BEZIER:
      return new BezierBeam(abstractRender, renderAttributes);
    case SINGLE:
    default:
      return new SingleBeam(abstractRender, renderAttributes);
    }
  }
}

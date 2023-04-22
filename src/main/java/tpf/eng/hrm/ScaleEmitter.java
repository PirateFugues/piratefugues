// code by jph
package tpf.eng.hrm;

import java.io.Serializable;
import java.util.Set;

import tpf.eng.Tone;
import tpf.eng.sca.Scale;

public abstract class ScaleEmitter implements Serializable {
  protected final Scale scale;

  public ScaleEmitter(Scale scale) {
    this.scale = scale;
    finish(); // mandatory call to initialize state variables
  }

  public final Scale getScale() {
    return scale;
  }

  public abstract Integer digest(int ticks, Set<Tone> set);

  /** finishes the current feed and resets {@link ScaleEmitter}
   * 
   * @return what digest would return at this point of feed */
  public abstract Integer finish();
}

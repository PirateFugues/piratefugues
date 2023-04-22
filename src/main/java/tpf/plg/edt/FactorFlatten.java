// code by jph
package tpf.plg.edt;

import java.util.function.Consumer;

import tpf.eng.mus.Repertoire;
import tpf.eng.mus.Voice;

class FactorFlatten implements Consumer<Voice> {
  final Repertoire repertoire;

  public FactorFlatten(Repertoire repertoire) {
    this.repertoire = repertoire;
  }

  @Override
  public void accept(Voice voice) {
    repertoire.factor(voice);
  }
}

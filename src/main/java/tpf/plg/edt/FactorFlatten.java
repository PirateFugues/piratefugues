// code by jph
package tpf.plg.edt;

import java.util.function.Consumer;

import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Repertoire;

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

// code by jph
package tpf.syn.var;

import java.util.Collection;
import java.util.LinkedList;
import java.util.stream.Stream;

import eng.Scale;
import eng.Torrent;
import sys.mat.IntRange;
import tpf.eng.sca.Scales;

/** shifts all notes by a constant offset along a scale */
class TransposeVariation extends ScalarVariation {
  TransposeVariation(Scale scale) {
    super(scale);
  }

  @Override
  public Stream<Torrent> vary(Torrent torrent) {
    Collection<Torrent> collection = new LinkedList<>();
    for (int delta : IntRange.positive(scale.getPeriod()))
      collection.add(Scales.transpose(scale, torrent, delta));
    return collection.stream();
  }
}

// code by jph
package tpf.syn.var;

import java.util.Collection;
import java.util.LinkedList;
import java.util.stream.Stream;

import sys.mat.IntRange;
import tpf.eng.sca.Scale;
import tpf.syn.Torrent;

/** shifts all notes by a constant offset along a scale */
class TransposeVariation extends ScalarVariation {
  TransposeVariation(Scale scale) {
    super(scale);
  }

  @Override
  public Stream<Torrent> vary(Torrent torrent) {
    Collection<Torrent> collection = new LinkedList<>();
    for (int delta : new IntRange(scale.getPeriod()))
      collection.add(scale.transpose(torrent, delta));
    return collection.stream();
  }
}

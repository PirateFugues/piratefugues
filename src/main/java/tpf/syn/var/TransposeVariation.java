// code by jph
package tpf.syn.var;

import java.util.Collection;
import java.util.LinkedList;
import java.util.stream.Stream;

import ch.alpine.sonata.Scale;
import ch.alpine.sonata.ScaleTranspose;
import ch.alpine.sonata.Torrent;
import sys.mat.IntRange;

/** shifts all notes by a constant offset along a scale */
class TransposeVariation extends ScalarVariation {
  private final ScaleTranspose scaleTranspose;

  TransposeVariation(Scale scale) {
    super(scale);
    scaleTranspose = new ScaleTranspose(scale);
  }

  @Override
  public Stream<Torrent> vary(Torrent torrent) {
    Collection<Torrent> collection = new LinkedList<>();
    for (int delta : IntRange.positive(scale.size()))
      collection.add(scaleTranspose.transpose(torrent, delta));
    return collection.stream();
  }
}

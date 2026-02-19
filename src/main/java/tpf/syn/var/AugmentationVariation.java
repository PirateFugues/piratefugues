// code by jph
package tpf.syn.var;

import java.util.Collection;
import java.util.LinkedList;
import java.util.stream.Stream;

import ch.alpine.sonata.Note;
import ch.alpine.sonata.Torrent;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;

/** Augmentation exists in Bach fugues, but occurs relative infrequently.
 * Since an augmented melody has a different number of ticks from the original,
 * the {@link Torrent}s are difficult to handle.
 * The Pirate Fugues does not yet support Augmentation. */
class AugmentationVariation implements AbstractVariation {
  final Scalar fraction;

  AugmentationVariation(Scalar fraction) {
    this.fraction = fraction;
  }

  @Override
  public Stream<Torrent> vary(Torrent torrent) {
    Collection<Torrent> collection = new LinkedList<>();
    Torrent clone = torrent.cloneTorrent(); // ??? implement explicitly
    for (Note note : clone)
      note.setTicks(Math.max(1, Scalars.intValueExact(fraction.multiply(RealScalar.of(note.ticks())))));
    collection.add(clone);
    return collection.stream();
  }
}

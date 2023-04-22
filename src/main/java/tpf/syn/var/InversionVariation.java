// code by jph
package tpf.syn.var;

import java.util.stream.Stream;

import tpf.eng.sca.Scale;
import tpf.syn.Torrent;

class InversionVariation extends ScalarVariation {
  final int mirror = 0;

  InversionVariation(Scale scale) {
    super(scale);
  }

  @Override
  public Stream<Torrent> vary(Torrent torrent) {
    return Stream.of(torrent, scale.inversion(torrent, mirror));
  }
}

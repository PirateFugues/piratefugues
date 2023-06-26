//// code by jph
//package tpf.syn.var;
//
//import java.util.stream.Stream;
//
//import eng.Scale;
//import eng.Torrent;
//import tpf.eng.sca.Scales;
//
//class InversionVariation extends ScalarVariation {
//  final int mirror = 0;
//
//  InversionVariation(Scale scale) {
//    super(scale);
//  }
//
//  @Override
//  public Stream<Torrent> vary(Torrent torrent) {
//    return Stream.of(torrent, Scales.inversion(scale, torrent, mirror));
//  }
//}

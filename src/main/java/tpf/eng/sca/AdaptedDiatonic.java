//// code by jph
//package tpf.eng.sca;
//
//import java.util.EnumMap;
//import java.util.EnumSet;
//import java.util.Map;
//import java.util.Set;
//import java.util.stream.Collectors;
//import java.util.stream.Stream;
//
//import eng.DiatoneAlter;
//import eng.DiatonicScale;
//import eng.Hepta;
//import eng.HeptatonicScale;
//import eng.KeySignature;
//import eng.Natur;
//import eng.Tone;
//import sys.mat.TokenStream;
//
//// the task of AdaptedDiatonic is to adapt a HeptatonicScale to cater for alterations ...
//// TODO TPF the task here is: stream of tones give valid hepta?
//// used only for transpose
//public class AdaptedDiatonic extends HeptatonicScale { // TODO TPF class misnomer
//  // in the future this should go via diatoneMaps if at all
//  @Deprecated
//  public static AdaptedDiatonic create(DiatonicScale diatonicScale, Stream<DiatoneAlter> stream) throws Exception {
//    Map<Natur, DiatoneAlter> map = new EnumMap<>(diatonicScale.map());
//    // ---
//    Set<Natur> myUnique = EnumSet.noneOf(Natur.class);
//    for (DiatoneAlter tone : stream.collect(Collectors.toSet())) {
//      Natur natur = tone.natur();
//      if (myUnique.add(natur)) {
//        
//        map.remove(tone.natur());
//        map.put(natur, tone);
//      } else
//        throw new RuntimeException("ambiguous");
//    }
//    return new AdaptedDiatonic(Hepta.from(map.values()));
//  }
//
//  private AdaptedDiatonic(Hepta myHepta) {
//    super(myHepta);
//  }
//
//  public static Set<Tone> setFromString(String string) {
//    return TokenStream.of(string).map(Tone::from).collect(Collectors.toSet());
//  }
//
//  public static void test(KeySignature keySignature, String string) {
//    try {
//      create(keySignature.diatonicScale(), setFromString(string).stream()).printToneTable();
//    } catch (Exception exception) {
//      exception.printStackTrace();
//    }
//  }
//}

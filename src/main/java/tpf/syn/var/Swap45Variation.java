//// code by jph
//package tpf.syn.var;
//
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import eng.DiatonicScale;
//import eng.Scale;
//
//class Swap45Variation extends BlurVariation {
//  private static Map<Integer, List<Integer>> map = new HashMap<>() {
//    {
//      put(3, Arrays.asList(3, 4));
//      put(4, Arrays.asList(4, 3));
//      put(-3, Arrays.asList(-3, -4));
//      put(-4, Arrays.asList(-4, -3));
//    }
//  };
//
//  Swap45Variation(Scale diatonicScale) {
//    super(diatonicScale);
//    if (!(diatonicScale instanceof DiatonicScale))
//      throw new RuntimeException("swap 45 requires diatonic scale");
//  }
//
//  @Override
//  Map<Integer, List<Integer>> getBlurMap() {
//    return map;
//  }
//}

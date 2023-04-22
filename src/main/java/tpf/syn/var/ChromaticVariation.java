// code by jph
package tpf.syn.var;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import tpf.eng.PitchFlow;
import tpf.eng.sca.ChromaticScale;

class ChromaticVariation extends BlurVariation {
  private static Map<Integer, List<Integer>> map = new HashMap<>();
  static {
    for (PitchFlow flow : PitchFlow.values())
      for (Integer myInteger : flow.myList)
        if (myInteger != null)
          map.put(myInteger, flow.myList);
  }

  ChromaticVariation(ChromaticScale chromaticScale) {
    super(chromaticScale);
  }

  @Override
  Map<Integer, List<Integer>> getBlurMap() {
    return map;
  }
}

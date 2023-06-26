//// code by jph
//package tpf.eng.mod;
//
//import java.util.Map.Entry;
//import java.util.NavigableMap;
//import java.util.TreeMap;
//
//import eng.DodecatonicScale;
//import eng.Hepta;
//import eng.HeptatonicScale;
//import eng.Tone;
//import tpf.dep.Score;
//
//public class HeptaModel {
//  final Score myScore;
//  private NavigableMap<Integer, DodecatonicScale> navigableMap = new TreeMap<>();
//
//  // public static NavigableMap<Integer, ChromaticScale> singleton(ChromaticScale myChromaticScale) {
//  // NavigableMap<Integer, ChromaticScale> myNavigableMap = new TreeMap<>();
//  // myNavigableMap.put(0, myChromaticScale);
//  // return myNavigableMap;
//  // }
//  public HeptaModel(Score score) {
//    this.myScore = score;
//    update();
//  }
//
//  private void update() {
//    navigableMap.clear();
//    navigableMap.put(-1, myScore.keySignature.chromaticScale());
//    for (Entry<Integer, Hepta> entry : myScore.hepta.entrySet()) {
//      int ticks = entry.getKey();
//      Hepta myHepta = entry.getValue();
//      navigableMap.put(ticks, //
//          // TODO TPF algo is preliminary
//          DodecatonicScale.create(myScore.keySignature.chromaticScale(), myHepta));
//    }
//  }
//
//  private Hepta getHeptaAt(int ticks) {
//    Entry<Integer, Hepta> entry = myScore.hepta.lowerEntry(ticks + 1);
//    return entry == null ? //
//        myScore.keySignature.hepta : entry.getValue();
//  }
//
//  private void private_install(int ticks, Hepta hepta) {
//    myScore.hepta.put(ticks, hepta);
//    update();
//    heptaChanged();
//  }
//
//  private void private_remove(int ticks) {
//    Hepta hepta = myScore.hepta.remove(ticks);
//    if (hepta != null) {
//      update();
//      heptaChanged();
//    }
//  }
//
//  public void heptaChanged() {
//    // empty by design
//  }
//
//  // ---
//  public void installDefault(final int ticks) {
//    private_install(ticks, getHeptaAt(ticks));
//  }
//
//  public void installHepta(int ticks, Hepta hepta) {
//    private_install(ticks, hepta);
//  }
//
//  public void installTone(int ticks, Tone tone) {
//    private_install(ticks, getHeptaAt(ticks).withModified(tone.diatone, tone.alter));
//  }
//
//  public void remove(int ticks) {
//    private_remove(ticks);
//  }
//
//  // ---
//  public HeptatonicScale getHeptatonicScaleAt(int ticks) {
//    return new HeptatonicScale(getHeptaAt(ticks));
//  }
//
//  public DodecatonicScale getDodecatonicScaleAt(int ticks) {
//    return navigableMap.lowerEntry(ticks + 1).getValue();
//  }
//
//  public boolean containsPitch(int ticks, int pitch) {
//    Hepta hepta = getHeptaAt(ticks);
//    return hepta.containsPitch(pitch);
//  }
//
//  public boolean isToneImpliedAt(int ticks, Tone tone) {
//    return getDodecatonicScaleAt(ticks).containsTone(tone);
//  }
//
//  public boolean isToneInsideAt(int ticks, Tone tone) {
//    return getHeptaAt(ticks).containsTone(tone);
//  }
//  // ------------------------ TODO TPF APPROVE ------------------------
//  // public void update() {
//  // Heptas.updateCoverMap(myScoreModel.myScore, myNavigableMap);
//  // }
//  // @Deprecated
//  // public ChromaticScale getChromaticScaleAt(int ticks) {
//  // return myNavigableMap.lowerEntry(ticks + 1).getValue();
//  // }
//}

//// code by jph
//package tpf.eng.sca;
//
//import eng.Diatone;
//import eng.Hepta;
//import eng.HeptaVector;
//import eng.KeySignature;
//import eng.QuintenZirkel;
//import eng.Tone;
//
//abstract class ChromaticHepta implements HeptaFormat {
//  final int ref;
//
//  /** typically {@link KeySignature}.type
//   * 
//   * @param ref */
//  protected ChromaticHepta(int ref) {
//    this.ref = ref;
//  }
//
//  public String toString(Hepta hepta, final int type) {
//    Tone myBaseTone = QuintenZirkel.byOrdinal(type);
//    StringBuilder stringBuilder = new StringBuilder();
//    for (Diatone diatone : Diatone.values()) {
//      final int alter = hepta.getTone(diatone.ordinal()).alter;
//      Tone myTone = new HeptaVector(type).getTone(diatone.ordinal());
//      if (alter != myTone.alter) {
//        Tone rep = Tone.mod12(diatone, alter);
//        stringBuilder.append(forTone(rep) + " ");
//      }
//    }
//    return forTone(myBaseTone).toUpperCase() + (0 == stringBuilder.length() ? "" : "[" + stringBuilder.toString().trim() + "]");
//  }
//
//  abstract String forTone(Tone myTone);
//
//  @Override
//  public String format(Hepta hepta) {
//    return toString(hepta, hepta.getType(ref));
//  }
//}

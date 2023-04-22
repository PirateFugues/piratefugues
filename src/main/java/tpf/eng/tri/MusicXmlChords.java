// code by jph
package tpf.eng.tri;

import tpf.enc.adv.XmlMeta;
import tpf.eng.Tone;

/** Chord labels of Sibelius match chord labels of Lilypond.
 * 
 * Chord labels of Finale 2011 are different: for instance, Cdim (Finale) instead of Co (Lilypond). */
public class MusicXmlChords implements ChromaticTriads {
  /** @param tone
   * @param myText is not used to encourage application canonic chord labels
   * @param myKind
   * @return */
  static String of(Tone tone, String myText, String myKind) {
    StringBuilder myStringBuffer = new StringBuilder();
    myStringBuffer.append("<harmony>");
    myStringBuffer.append("<root>");
    myStringBuffer.append("<root-step>" + XmlMeta.stepOf(tone) + "</root-step>");
    int alter = tone.alter;
    if (alter != 0)
      myStringBuffer.append("<root-alter>" + alter + "</root-alter>");
    myStringBuffer.append("</root>");
    // <kind text=\"" + myText + "\"> for non-canonic labeling in Finale 2011
    myStringBuffer.append("<kind>" + myKind + "</kind>");
    // myStringBuffer.append("<staff>1</staff>");
    myStringBuffer.append("</harmony>");
    return myStringBuffer.toString();
  }

  @Override
  public String major(Tone tone) {
    return of(tone, "", "major");
  }

  @Override
  public String minor(Tone tone) {
    return of(tone, "m", "minor");
  }

  @Override
  public String diminished(Tone tone) {
    return of(tone, "o", "diminished");
  }

  @Override
  public String majorSixth(Tone tone) {
    return of(tone, "6", "major-sixth");
  }

  @Override
  public String augmented(Tone tone) {
    return of(tone, "+", "augmented");
  }

  @Override
  public String diminishedSeventh(Tone tone) {
    return of(tone, "o7", "diminished-seventh");
  }
}

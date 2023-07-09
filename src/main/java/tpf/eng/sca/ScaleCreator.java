// code by jph
package tpf.eng.sca;

import java.util.EnumMap;
import java.util.Map;

import eng.DiatoneAlter;
import eng.Natur;
import eng.Naturs;
import eng.Scale;
import eng.Tone;

/** blues and pentatonic scales taken from Alyanaki 2011 */
class ScaleCreator {
  private final Map<Natur, DiatoneAlter> map = new EnumMap<>(Natur.class);

  private ScaleCreator() {
  }

  public Scale compile() {
    return new Scale(map);
  }

  /** @param myInt holds list of pitches of scale in C
   * @param tonic for transposition into scale in tonic
   * @return */
  public static Scale fromPitchList(int[] myInt, int tonic) {
    Scale scale = Naturs.keySignature(Natur.fromPitch(tonic)).dodecatonicScale(); // not tested
    ScaleCreator scaleCreator = new ScaleCreator();
    for (int pitch : myInt) {
      Tone tone = scale.getTone(pitch + tonic);
      scaleCreator.map.put(tone.diatoneAlter().natur(), tone.diatoneAlter());
    }
    return scaleCreator.compile();
  }

  /** Characteristic of Blues, close relative to Minor Pentatonic.
   * 
   * @param tonic
   * @return */
  public static Scale getBlues(int tonic) {
    return fromPitchList(new int[] { 0, 3, 5, 6, 7, 10 }, tonic);
  }

  /** Used in jazz
   * 
   * @param tonic
   * @return */
  public static Scale getWholeTone(int tonic) {
    return fromPitchList(new int[] { 0, 2, 4, 6, 8, 10 }, tonic);
  }

  /** Used in Jewish, Arab music
   * 
   * @param tonic
   * @return */
  public static Scale getJewish(int tonic) {
    return fromPitchList(new int[] { 0, 1, 4, 5, 7, 8, 10 }, tonic);
  }

  /** Used in Arab music (Maqam Hijaz Kar Kurd)
   * 
   * @param tonic
   * @return */
  public static Scale getDoubleHarmonic(int tonic) {
    return fromPitchList(new int[] { 0, 1, 4, 5, 7, 8, 11 }, tonic);
  }

  /** Chinese, Vietnamese music
   * 
   * @param tonic
   * @return */
  public static Scale getPentatonicMajor(int tonic) {
    return fromPitchList(new int[] { 0, 2, 4, 7, 9 }, tonic);
  }

  /** Chinese, Vietnamese music. Relative minor to Pentatonic Major
   * 
   * @param tonic
   * @return */
  public static Scale getPentatonicMinor(int tonic) {
    return fromPitchList(new int[] { 0, 3, 5, 7, 10 }, tonic);
  }

  /** Japanese
   * 
   * @param tonic
   * @return */
  public static Scale getInsen(int tonic) {
    return fromPitchList(new int[] { 0, 1, 5, 7, 10 }, tonic);
  }

  /** Japanese
   * 
   * @param tonic
   * @return */
  public static Scale getHirajoshi(int tonic) {
    return fromPitchList(new int[] { 0, 1, 5, 7, 8 }, tonic);
  }
}

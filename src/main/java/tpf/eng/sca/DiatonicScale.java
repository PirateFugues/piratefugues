// code by jph
package tpf.eng.sca;

import tpf.eng.dia.Hepta;

/** A diatonic scale is a {@link HeptatonicScale} that includes
 * five whole steps and two half steps in each octave,
 * in which the two half steps are separated from each other by
 * either two or three whole steps,
 * depending on their position in the scale.
 * This pattern ensures that, in a diatonic scale spanning more than one octave,
 * all the half steps are maximally separated from each other
 * (i.e. separated by at least two whole steps).
 * Wide usage: Western, Indian, Arab music
 * 
 * @see https://en.wikipedia.org/wiki/Diatonic_scale */
public class DiatonicScale extends HeptatonicScale {
  public DiatonicScale(int type) {
    super(Hepta.fromType(type));
  }
}

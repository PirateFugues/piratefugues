// code by jph
package tpf.gui.eng;

import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
public enum NoteFlavor {
  MODERN, //
  /** Mensural, Neomensural, Petrucci */
  MENSUR, //
  /** Editio Vaticana, Editio Medicaea, Hufnagel */
  // Gregorian chant
  /** only one style */
  // Kievan
  ;
}

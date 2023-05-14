// code by jph
package tpf.eng.mus;

import java.awt.Dimension;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;

import sys.col.ImageConvert;
import sys.gui.ComponentFactory;

/** Not supported:
 * 
 * Sudden changes in dynamics may be notated by adding the word subito (Italian for suddenly) as a prefix or suffix to the new dynamic notation.
 * Accented notes (notes to emphasize or play louder compared to surrounding notes) can be notated
 * sforzando, sforzato, forzando or forzato (abbreviated sfz, sf, or fz) ("forcing" or "forced" accent).
 * 
 * The fortepiano notation fp indicates a forte followed immediately by piano.
 * Sforzando piano (sfzp or sfp) indicates a sforzando followed immediately by piano.
 * 
 * Rinforzando, rfz or rf (literally "reinforcing") indicates that several notes, or a short phrase, are to be emphasized. */
public enum Dynamics {
  /** pianississimo and meaning "very very soft" */
  ppp("pianississimo"), //
  /** pianissimo and meaning "very soft" */
  pp("pianissimo"), //
  /** piano, meaning "soft" */
  p("piano"), //
  /** mezzo-piano, meaning "moderately soft" */
  mp("mezzo-piano"), //
  /** mezzo-forte, meaning "moderately loud" */
  mf("mezzo-forte"), //
  /** forte, meaning "loud" */
  f("forte"), //
  /** fortissimo and meaning "very loud" */
  ff("fortissimo"), //
  /** fortississimo and meaning "very very loud" */
  fff("fortississimo"), //
  ;

  public final String string;
  public final int velocity;
  /** icon for menu item */
  public final ImageIcon imageIcon;
  /** image for rendering */
  public final BufferedImage lightIcon;
  public final BufferedImage faintIcon;

  private Dynamics(String myString) {
    this.string = myString;
    this.velocity = 127 + 16 * (ordinal() - 7);
    imageIcon = ComponentFactory.getIcon("dynamics/icon." + name() + ".png");
    lightIcon = ImageConvert.reduceIntensity(imageIcon.getImage(), 0.7);
    faintIcon = ImageConvert.reduceIntensity(imageIcon.getImage(), 0.25);
  }

  public double volume() {
    return velocity / 127.;
  }

  public Dynamics loop(int delta) {
    Dynamics[] dynamics = Dynamics.values();
    return dynamics[Math.floorMod(ordinal() + delta, dynamics.length)];
  }

  public boolean leq(Dynamics dynamics) {
    return ordinal() <= dynamics.ordinal();
  }

  /** image icons are 50x28 unscaled
   * 
   * @param zoom
   * @return */
  public static Dimension getDimension(int zoom) {
    int height = (28 - 12) + zoom * 3;
    return new Dimension((int) Math.round(height * 50 / 28.), height);
  }
}

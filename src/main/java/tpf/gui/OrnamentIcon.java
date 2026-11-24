// code by jph
package tpf.gui;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.ImageIcon;

import ch.alpine.sonata.Ornament;
import ch.alpine.sonata.Stem;
import ch.alpine.tensor.ext.MergeIllegal;
import sys.img.ImageConvert;

public class OrnamentIcon {
  public static final Map<Ornament, OrnamentIcon> MAP = Collections.unmodifiableMap(Stream.of(Ornament.values()) //
      .collect(Collectors.toMap( //
          k -> k, //
          OrnamentIcon::new, //
          MergeIllegal.operator(), () -> new EnumMap<>(Ornament.class))));
  // ---
  /** for menu */
  public final ImageIcon imageIconHi;
  /** graphics when stems point upwards */
  private final BufferedImage lightIconHi;
  /** graphics when stems point downwards: marcato and fermata */
  private final BufferedImage lightIconLo;

  public OrnamentIcon(Ornament ornament) {
    String title = "icon." + ornament.name().toLowerCase() + ".png";
    imageIconHi = ComponentFactory.getIcon("ornament_hi/" + title);
    // File file = ;
    ImageIcon myImageIconLo = ComponentFactory.getIcon("ornament_lo/" + title);
    // TODO NOTATION
    // : imageIconHi;
    boolean nok = imageIconHi == null || imageIconHi.getIconWidth() < 0;
    lightIconHi = nok ? null : ImageConvert.reduceIntensity(imageIconHi.getImage(), 0.7);
    nok = myImageIconLo == null || myImageIconLo.getIconWidth() < 0;
    lightIconLo = nok ? null : ImageConvert.reduceIntensity(myImageIconLo.getImage(), 0.7);
  }

  public Image getLightIcon(Stem stem) {
    return stem.equals(Stem.UP) ? lightIconHi : lightIconLo;
  }
}

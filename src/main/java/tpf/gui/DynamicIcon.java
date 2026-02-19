// code by jph
package tpf.gui;

import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.ImageIcon;

import ch.alpine.sonata.Dynamic;
import ch.alpine.tensor.ext.MergeIllegal;
import sys.col.ImageConvert;

public class DynamicIcon {
  public static final Map<Dynamic, DynamicIcon> MAP = Collections.unmodifiableMap(Stream.of(Dynamic.values()) //
      .collect(Collectors.toMap( //
          k -> k, //
          DynamicIcon::new, //
          MergeIllegal.operator(), () -> new EnumMap<>(Dynamic.class))));
  public final ImageIcon imageIcon;
  public final BufferedImage lightIcon;
  public final BufferedImage faintIcon;

  public DynamicIcon(Dynamic dynamics) {
    imageIcon = ComponentFactory.getIcon("dynamics/icon." + dynamics.name().toLowerCase() + ".png");
    lightIcon = ImageConvert.reduceIntensity(imageIcon.getImage(), 0.7);
    faintIcon = ImageConvert.reduceIntensity(imageIcon.getImage(), 0.25);
  }
}

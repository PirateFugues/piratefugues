package tpf.gui;

import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.ImageIcon;

import ch.alpine.tensor.ext.MergeIllegal;
import ch.alpine.tensor.ext.ResourceData;
import eng.Dynamics;
import sys.col.ImageConvert;

public class DynamicsIcon {
  public static final Map<Dynamics, DynamicsIcon> MAP = Stream.of(Dynamics.values()) //
      .collect(Collectors.toMap( //
          k -> k, //
          DynamicsIcon::new, //
          MergeIllegal.operator(), () -> new EnumMap<>(Dynamics.class)));

  public final ImageIcon imageIcon;
  public final BufferedImage lightIcon;
  public final BufferedImage faintIcon;

  public DynamicsIcon(Dynamics dynamics) {
    imageIcon = new ImageIcon(ResourceData.bufferedImage("/tpf/img/dynamics/icon." + dynamics.name() + ".png"));
    lightIcon = ImageConvert.reduceIntensity(imageIcon.getImage(), 0.7);
    faintIcon = ImageConvert.reduceIntensity(imageIcon.getImage(), 0.25);

  }
}

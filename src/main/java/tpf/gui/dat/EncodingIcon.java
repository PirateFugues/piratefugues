package tpf.gui.dat;

import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.ImageIcon;

import ch.alpine.tensor.ext.MergeIllegal;
import eng.enc.Encoding;
import eng.gui.ComponentFactory;

public enum EncodingIcon {
  ;
  /**
   * 
   */
  public static final Map<Encoding, ImageIcon> MAP = Stream.of(Encoding.values()) //
      .collect(Collectors.toMap( //
          k -> k, //
          v -> ComponentFactory.getIcon("format/icon." + v.name().toLowerCase() + ".png"), //
          MergeIllegal.operator(), () -> new EnumMap<>(Encoding.class)));
}

// code by jph
package tpf.gui.dat;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.ImageIcon;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.tensor.ext.MergeIllegal;
import tpf.gui.ComponentFactory;

public enum EncodingIcon {
  ;
  /**
   * 
   */
  public static final Map<Encoding, ImageIcon> MAP = Collections.unmodifiableMap(Stream.of(Encoding.values()) //
      .collect(Collectors.toMap( //
          k -> k, //
          k -> ComponentFactory.getIcon("format/icon." + k.name().toLowerCase() + ".png"), //
          MergeIllegal.operator(), () -> new EnumMap<>(Encoding.class))));
}

// code by jph
package tpf.gui;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.ImageIcon;

import ch.alpine.sonata.Stem;
import ch.alpine.tensor.ext.MergeIllegal;

public enum StemIcon {
  ;
  public static final Map<Stem, ImageIcon> MAP = Collections.unmodifiableMap(Stream.of(Stem.values()) //
      .collect(Collectors.toMap( //
          k -> k, //
          k -> ComponentFactory.getIcon("stem/icon.arr." + k.toString().toLowerCase() + ".gif"), //
          MergeIllegal.operator(), () -> new EnumMap<>(Stem.class))));
}

package tpf.gui;

import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.ImageIcon;

import ch.alpine.tensor.ext.MergeIllegal;
import eng.Stem;

public enum StemIcon {
  ;
  public static final Map<Stem, ImageIcon> MAP = Stream.of(Stem.values()) //
      .collect(Collectors.toMap( //
          k -> k, //
          k -> ComponentFactory.getIcon("/tpf/img/stem/icon.arr." + k.toString().toLowerCase() + ".gif"), //
          MergeIllegal.operator(), () -> new EnumMap<>(Stem.class)));
}

// code by jph
package tpf.gui;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.ImageIcon;

import ch.alpine.tensor.ext.MergeIllegal;
import ch.alpine.tensor.ext.ResourceData;
import eng.Clef;
import sys.gui.EnumMenu;
import tpf.eng.mod.ClefBoundsModel;

public abstract class ClefMenu extends EnumMenu<Clef> {
  public static final Map<Clef, ImageIcon> MAP = Stream.of(Clef.values()) //
      .collect(Collectors.toMap( //
          k -> k, //
          v -> new ImageIcon(ResourceData.bufferedImage("/tpf/img/clef/clef." + v.toString().toLowerCase() + ".png")), //
          MergeIllegal.operator(), () -> new EnumMap<>(Clef.class)));
  // ---
  final ClefBoundsModel clefBoundsModel;

  public ClefMenu(ClefBoundsModel clefBoundsModel) {
    this.clefBoundsModel = clefBoundsModel;
  }

  @Override
  protected List<Clef> getList() {
    return Arrays.asList(Clef.values());
  }

  @Override
  protected ImageIcon getImageIcon(Clef clef) {
    return MAP.get(clef);
  }

  @Override
  protected String getString(Clef clef) {
    return clef.toString() + " " + clefBoundsModel.getPitchRange(clef); // can drop if necessary
  }
}

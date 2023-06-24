// code by jph
package tpf.syn.var;

import java.io.File;
import java.util.function.Function;

import javax.swing.ImageIcon;

import eng.ChromaticScale;
import eng.DiatonicScale;
import eng.Scale;
import eng.gui.ComponentFactory;

public enum Variation {
  TRANSPOSE(scale -> new TransposeVariation(scale)), // TransposeVariation
  /** TODO TPF the following is not very elegant !!! use ChromaticBlur for non-diatonic scales! */
  SWAP45(scale -> scale instanceof DiatonicScale ? new Swap45Variation(scale) : new ChromaticVariation((ChromaticScale) scale)), // HarmonyVariation
  INVERSION(scale -> new InversionVariation(scale)), // InversionVariation
  // RETROGRADE, // = reverse // not yet implemented
  // AUGMENTATION, // Augmentation // not yet implemented
  ;

  // ---
  private final Function<Scale, AbstractVariation> function;
  public final ImageIcon imageIcon = ComponentFactory.getIcon("variation" + File.separator + "icon." + toString().toLowerCase() + ".png");

  private Variation(Function<Scale, AbstractVariation> function) {
    this.function = function;
  }

  public AbstractVariation getAbstractVariation(Scale scale) {
    return function.apply(scale);
  }
}

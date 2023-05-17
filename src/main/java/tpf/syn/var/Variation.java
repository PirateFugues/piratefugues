// code by jph
package tpf.syn.var;

import java.io.File;
import java.util.function.Function;

import javax.swing.ImageIcon;

import eng.ChromaticScale;
import eng.DiatonicScale;
import eng.Scale;
import sys.gui.ComponentFactory;

public enum Variation {
  TRANSPOSE(myScale -> new TransposeVariation(myScale)), // TransposeVariation
  /** TODO the following is not very elegant !!! use ChromaticBlur for non-diatonic scales! */
  SWAP45(myScale -> myScale instanceof DiatonicScale ? new Swap45Variation(myScale) : new ChromaticVariation((ChromaticScale) myScale)), // HarmonyVariation
  INVERSION(myScale -> new InversionVariation(myScale)), // InversionVariation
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

// code by jph
package tpf.enc.adv;

import sys.mat.Fraction;

/** Lilypond specific PropertyCacher for tuplets */
abstract class TupletCacher extends PropertyCacher {
  private Fraction tuplet = new Fraction(1, 1);

  public void handle(XmlNote myXmlNote) {
    boolean hasTimeModification = myXmlNote.hasTimeModification();
    if (hasTimeModification)
      if (!tuplet.equals(Fraction.ONE) && !tuplet.equals(myXmlNote.getTuplet()))
        handle(false); // tear down old tuplet, and right away open new below
    tuplet = myXmlNote.getTuplet();
    handle(hasTimeModification);
  }

  @Override
  protected final void beginProperty() {
    writeTuplet("\\tuplet " + tuplet.reciprocal() + " { ");
  }

  @Override
  protected final void endProperty() {
    writeTuplet("} ");
  }

  public abstract void writeTuplet(String myString);
}

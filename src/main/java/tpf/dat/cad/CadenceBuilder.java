// code by jph
package tpf.dat.cad;

import eng.scr.Score;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dat.sum.CadenceDatabaseHtml;
import tpf.dat.sum.Overview;
import tpf.utl.ext.Normalization;

/** dynamically available component of {@link CadenceStatic} */
class CadenceBuilder extends Overview {
  final CadenceDatabase cadenceDatabase = new CadenceDatabase();

  @Override
  public void visit(Tag tag) {
    Score score = ScoreIO.read(tag);
    Normalization.keySignature0(score);
    boolean success = cadenceDatabase.feed(score);
    if (!success)
      System.out.println("fail feed " + tag);
  }

  @Override
  protected void openAction() {
    new CadenceDatabaseHtml(cadenceDatabase).openAction();
  }
}

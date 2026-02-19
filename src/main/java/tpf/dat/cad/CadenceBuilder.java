// code by jph
package tpf.dat.cad;

import java.io.IOException;
import java.io.UncheckedIOException;

import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.Normalization;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.sum.CadenceDatabaseHtml;
import tpf.dat.sum.Overview;

/** dynamically available component of {@link CadenceStatic} */
class CadenceBuilder extends Overview {
  final CadenceDatabase cadenceDatabase = new CadenceDatabase();

  @Override
  public void visit(Tag tag) {
    Score score = TagIO.read(tag);
    Normalization.keySignature0(score);
    boolean success = cadenceDatabase.feed(score);
    if (!success)
      System.out.println("fail feed " + tag);
  }

  @Override
  protected void openAction() {
    try {
      new CadenceDatabaseHtml(cadenceDatabase).openAction();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}

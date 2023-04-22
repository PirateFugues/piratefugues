// code by jph
package tpf.eng.mod;

import java.io.File;
import java.util.Set;

import javax.swing.JOptionPane;

import tpf.dat.Tag;
import tpf.enc.Encoding;
import tpf.eng.mus.Score;
import tpf.prj.bas.Condition;

class SaveableTagModel extends TagModel {
  private boolean queryFused;

  protected SaveableTagModel(Tag tag, Score score, Set<Condition> set) {
    super(tag, score, set);
    // ---
    queryFused = isOverrideDatabase();
  }

  private boolean isOverrideDatabase() {
    return sourceTag.musedata.isOfficial();
  }

  @Override
  public final synchronized void saveBlocking() {
    if (queryFused)
      queryFused = 0 != JOptionPane.showConfirmDialog(null, //
          "Modify score in collection?\nRemove write protection for\n\u3000" + sourceTag + "\nduring this session?", //
          "Really save?", JOptionPane.YES_NO_OPTION);
    if (queryFused)
      displayConfiguration.flashString("no save");
    else {
      // need to create file before creating tag
      File file = Encoding.NATIVE.putScore(sourceTag.musedata.directory, sourceTag.title, myScore, null);
      displayConfiguration.flashString("saved " + file);
      saveSubscribers.forEach(mySaveSubscriber -> mySaveSubscriber.save(sourceTag));
    }
  }
}

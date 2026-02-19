// code by jph
package tpf.eng.mod;

import java.nio.file.Path;
import java.util.Set;

import javax.swing.JOptionPane;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.scr.Score;
import tpf.dat.Tag;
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
      Path file = ScoreIO.write(Encoding.NATIVE, sourceTag.musedata.directory.toPath(), sourceTag.title, myScore, null);
      displayConfiguration.flashString("saved " + file);
      saveSubscribers.forEach(mySaveSubscriber -> mySaveSubscriber.save(sourceTag));
    }
  }
}

// code by jph
package tpf.eng.mod;

import java.util.Objects;
import java.util.Set;

import ch.alpine.sonata.scr.Score;
import tpf.dat.Tag;
import tpf.prj.bas.Condition;

public class CloneableTagModel extends TagModel {
  public CloneableTagModel(Tag tag, Score score, Set<Condition> set) {
    super(tag, score, set);
  }

  @Override
  public final synchronized void saveBlocking() {
    Tag tag = cloneAction();
    if (Objects.nonNull(tag))
      saveSubscribers.forEach(saveSubscriber -> saveSubscriber.save(tag));
  }
}

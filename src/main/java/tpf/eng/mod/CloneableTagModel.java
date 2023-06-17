// code by jph
package tpf.eng.mod;

import java.util.Objects;
import java.util.Set;

import tpf.dat.Tag;
import tpf.eng.mus.Score;
import tpf.prj.bas.Condition;

public class CloneableTagModel extends TagModel {
  public CloneableTagModel(Tag tag, Score score, Set<Condition> set) {
    super(tag, score, set);
  }

  @Override
  public final synchronized void saveBlocking() {
    Tag myTag = cloneAction();
    if (Objects.nonNull(myTag))
      saveSubscribers.forEach(saveSubscriber -> saveSubscriber.save(myTag));
  }
}

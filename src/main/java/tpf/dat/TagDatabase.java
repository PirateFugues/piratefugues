// code by jph
package tpf.dat;

import java.io.File;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import sys.Manager;
import tpf.Local;
import tpf.LocalItem;
import tpf.enc.Encoding;
import tpf.eng.mus.Score;

public abstract class TagDatabase {
  private final Manager manager = new Manager( //
      new File(Local.getInstance().getBranch(LocalItem.USER, "tagdatabase"), //
          getClass().getSimpleName() + ".properties"));
  private final int size;
  // ---
  private Set<Tag> set = new HashSet<>(); // prevent multiple messages
  private volatile boolean isDirty = false;

  protected TagDatabase() {
    size = manager.keySet().size();
    removeObsolete();
  }

  /** must only be called if indexing of Tags is up to date, for instance at startup */
  private void removeObsolete() {
    int count = 0;
    for (String string : manager.keySet()) {
      final boolean hasRequest;
      Tag tag = Tag.fromString(string);
      if (Objects.nonNull(tag))
        hasRequest = hasRequest(tag);
      else {
        hasRequest = false; // old key needs to be removed
        // Tag.findAllByTitle(myString.split("\\.")[1]).collect(Collectors.toList());
        for (Tag myNew : Tag.findAllByTitle(string.split("\\.")[1]))
          if (hasRequest(myNew) && !containsKey(myNew)) {
            setProperty(myNew, manager.getString(string, null)); // obtain value of old key
            System.out.println("move " + string + " to " + myNew);
            break;
          }
      }
      if (!hasRequest) {
        remove(string);
        ++count;
      }
    }
    if (0 < count)
      System.out.println(getClass().getSimpleName() + " removed " + count + ".");
  }

  private synchronized void flagDirty() {
    if (!isDirty) {
      isDirty = true;
      String string = getClass().getSimpleName(); // has to be outside of thread
      Runtime.getRuntime().addShutdownHook(new Thread() {
        @Override
        public void run() {
          System.out.println("ShutdownHook.run() " + string);
          manager.manifest();
          int total = manager.keySet().size();
          int delta = total - size;
          // if (delta != 0)
          System.out.println(string + " entries " + delta + " -> " + total + ".");
        }
      });
    }
  }

  protected boolean setProperty(Tag tag, String string) {
    if (Objects.nonNull(tag) && hasRequest(tag)) {
      if (!containsKey(tag))
        System.out.println(getClass().getSimpleName() + " adds " + tag.toString());
      manager.setProperty(tag.toString(), string);
      flagDirty();
      return true;
    }
    return false;
  }

  private void remove(String string) {
    System.out.println("remove " + string);
    manager.remove(string);
    flagDirty();
  }

  public boolean containsKey(Tag tag) {
    return manager.containsKey(tag.toString());
  }

  /** only intended for general maintenance
   * 
   * @param tag
   * @param string
   * @return */
  public final String getString(Tag tag, String string) {
    return manager.getString(tag.toString(), string);
  }

  protected final float getFloat(Tag tag, float myFloat) {
    return manager.getFloat(tag.toString(), myFloat);
  }

  protected final boolean getBoolean(Tag tag, boolean myBoolean) {
    return manager.getBoolean(tag.toString(), myBoolean);
  }

  public final void softFail(Encoding encoding, Score score) {
    if (hasRequest(encoding)) {
      System.out.println("not serviced " + getClass().getSimpleName());
      failAction(score);
    }
  }

  public final void softManifest(Tag tag, Score score) {
    if (hasRequest(tag.getEncoding()))
      queryAction(tag, score);
  }

  protected void checkHasRequest(String string, Tag tag) {
    if (!hasRequest(tag))
      if (set.add(tag))
        System.out.println(tag + " obsolete '" + string + "' request " + getClass().getSimpleName());
  }

  /** @param tag nonNull otherwise exception will be thrown
   * @return */
  public final boolean hasRequest(Tag tag) {
    return hasRequest(tag.getEncoding());
  }

  /** @param myTag is not null
   * @return */
  protected abstract boolean hasRequest(Encoding encoding);

  protected abstract void queryAction(Tag tag, Score score);

  protected abstract void failAction(Score score);
}

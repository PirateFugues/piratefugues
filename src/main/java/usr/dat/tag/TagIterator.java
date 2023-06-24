// code by jph
package usr.dat.tag;

import java.util.Collection;

import tpf.dat.MusedataIterator;
import tpf.dat.MusedataVisitor;
import tpf.dat.Tag;

/** similar to {@link MusedataIterator} */
class TagIterator {
  // should be implemented as MusedataIterator that loops over all and checks if in set
  public static void over(Collection<Tag> set, Collection<MusedataVisitor> myCollection) {
    for (MusedataVisitor myMusedataVisitor : myCollection)
      myMusedataVisitor.beforeAll(set.size());
    // ---
    for (Tag tag : set)
      for (MusedataVisitor myMusedataVisitor : myCollection)
        myMusedataVisitor.visit(tag);
    // ---
    for (MusedataVisitor myMusedataVisitor : myCollection)
      myMusedataVisitor.afterAll();
  }

  public static void inThread(final Collection<Tag> mySet, final Collection<MusedataVisitor> myCollection) {
    new Thread(() -> over(mySet, myCollection)).start();
  }
}

// code by jph
package usr.dat.tag;

import java.util.Collection;

import tpf.dat.MusedataIterator;
import tpf.dat.MusedataVisitor;
import tpf.dat.Tag;

/** similar to {@link MusedataIterator} */
class TagIterator {
  // should be implemented as MusedataIterator that loops over all and checks if in set
  public static void over(Collection<Tag> mySet, Collection<MusedataVisitor> myCollection) {
    for (MusedataVisitor myMusedataVisitor : myCollection)
      myMusedataVisitor.beforeAll(mySet.size());
    // ---
    for (Tag myTag : mySet)
      for (MusedataVisitor myMusedataVisitor : myCollection)
        myMusedataVisitor.visit(myTag);
    // ---
    for (MusedataVisitor myMusedataVisitor : myCollection)
      myMusedataVisitor.afterAll();
  }

  public static void inThread(final Collection<Tag> mySet, final Collection<MusedataVisitor> myCollection) {
    new Thread(() -> over(mySet, myCollection)).start();
  }
}

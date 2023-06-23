// code by jph
package tpf.dat;

import java.util.Collection;
import java.util.SortedSet;
import java.util.Timer;
import java.util.TimerTask;
import java.util.TreeSet;

public final class MusedataIterator {
  private static boolean keepAlive = true;

  public static void noMoreVisits() { // style no good
    keepAlive = false;
  }

  /** @param set will be duplicated into a sortedSet
   * @param collection */
  public static void over(Collection<Musedata> set, Collection<MusedataVisitor> collection) {
    SortedSet<Musedata> sortedSet = new TreeSet<>(set);
    final int total = sortedSet.stream().mapToInt(musedata -> (int) musedata.getTagStream().count()).sum();
    collection.forEach(musedataVisitor -> musedataVisitor.beforeAll(total));
    for (Musedata musedata : sortedSet) {
      collection.forEach(musedataVisitor -> musedataVisitor.beforeEach(musedata));
      musedata.getTagStream().forEach(tag -> {
        for (MusedataVisitor musedataVisitor : collection)
          if (keepAlive)
            try {
              musedataVisitor.visit(tag);
            } catch (Exception exception) {
              System.out.println("problem in " + tag);
              exception.printStackTrace();
            }
      });
      collection.forEach(musedataVisitor -> musedataVisitor.afterEach(musedata));
    }
    collection.forEach(MusedataVisitor::afterAll);
  }

  public static void inThread(Collection<Musedata> set, Collection<MusedataVisitor> collection) {
    new Thread(() -> over(set, collection)).start();
  }

  public static void inTimer(Timer timer, Collection<Musedata> set, Collection<MusedataVisitor> collection) {
    timer.schedule(new TimerTask() {
      @Override
      public void run() {
        over(set, collection);
      }
    }, 0);
  }
}

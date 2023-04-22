// code by jph
package usr.dat;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import sys.Filename;
import tpf.HcSvntDracones;
import tpf.Local;
import tpf.LocalItem;
import tpf.dat.ImportFileFilter;
import tpf.dat.Musedata;
import tpf.dat.Tag;

class IndexCheck {
  /** @param min
   * @param max
   * @return same as in Mathematica */
  public static List<Integer> range(int min, int max) {
    List<Integer> myList = new ArrayList<>();
    for (int val = min; val <= max; ++val)
      myList.add(val);
    return myList;
  }

  ImportFileFilter importFileFilter = new ImportFileFilter();
  Set<String> set = new HashSet<>(Arrays.asList("", "properties", "txt"));
  final Map<String, List<Tag>> myCollisions;
  final Set<Integer> myBWV = new TreeSet<>(range(1, 1128));

  public IndexCheck() {
    recur(Local.getInstance().getFile(LocalItem.Database));
    myCollisions = new TreeMap<>();
    Musedata.toTagStream(Musedata.values()).forEach(myTag -> {
      if (!myCollisions.containsKey(myTag.title))
        myCollisions.put(myTag.title, new LinkedList<>());
      myCollisions.get(myTag.title).add(myTag);
      // ---
      if (myTag.title.startsWith("bwv")) {
        int bwv = Integer.parseInt(myTag.title.substring(3, 7));
        myBWV.remove(bwv);
      }
    });
  }

  void recur(File myDirectory) {
    for (File file : myDirectory.listFiles())
      if (!importFileFilter.accept(file)) {
        if (file.isDirectory())
          recur(file);
        else {
          String ext = new Filename(file).extension().toLowerCase();
          if (!set.contains(ext))
            // if (myExt.equals("txt"))
            System.out.println("unid " + file);
        }
      }
  }

  /** print tag.title collisions, relevant for bulk export
   * 
   * @return */
  void printCollisions() {
    for (Entry<String, List<Tag>> myEntry : myCollisions.entrySet())
      if (1 < myEntry.getValue().size())
        System.out.println(myEntry.toString());
  }

  void printMissingBWV() {
    for (int bwv : myBWV)
      System.out.println(bwv);
    System.out.println("total missing: " + myBWV.size());
  }

  void openFirstCollision() throws IOException {
    for (Entry<String, List<Tag>> myEntry : myCollisions.entrySet())
      if (1 < myEntry.getValue().size()) {
        List<Tag> myList = myEntry.getValue();
        HcSvntDracones.addFrames(myList.get(0));
        HcSvntDracones.addFrames(myList.get(1));
        break;
      }
  }

  public static void main(String[] args) {
    IndexCheck myIndexCheck = new IndexCheck();
    myIndexCheck.printCollisions();
    myIndexCheck.printMissingBWV();
    // myIndexCheck.openFirstCollision();
  }
}

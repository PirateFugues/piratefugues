// code by jph
package usr.dat.jrp;

import java.io.File;
import java.util.List;

import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.ext.PathName;
import tpf.dat.Musedata;

class JosquinManifest {
  final JosquinProject myJosquinProject = new JosquinProject();
  private int writeCount = 0;

  private JosquinManifest() {
  }

  private void clearRenaissance() {
    for (Musedata myMusedata : myJosquinProject.myMap.values()) {
      System.out.println("[" + myMusedata.directory + "]");
      for (File myFile : myMusedata.directory.listFiles())
        if (PathName.of(myFile.toPath()).hasExtension("nvm")) {
          System.out.println("delete " + myFile);
          myFile.delete();
        }
    }
  }

  void visitAll() {
    myJosquinProject.streamMscoreXmlFiles().forEach(this::append);
  }

  void append(File myFile) {
    JosquinSplit myJosquinSplit = new JosquinSplit(myList -> store(myFile, myList));
    myJosquinSplit.processXml(myFile);
  }

  void store(File myFile, List<Score> myList) {
    PathName pathName = PathName.of(myFile.toPath());
    String title = pathName.title().toLowerCase();
    if (myList.size() == 1) {
      store(title, myList.get(0));
    } else {
      int count = 0;
      String format = myList.size() < 10 ? "%s_%d" : "%s_%02d";
      for (Score myScore : myList) {
        // char let = (char) ('a' + count);
        ++count;
        store(String.format(format, title, count), myScore);
      }
    }
  }

  void store(String myTitle, Score myScore) {
    Musedata myMusedata = myJosquinProject.myMap.get(myTitle.substring(0, 3).toLowerCase());
    File myDest = new File(myMusedata.directory, myTitle + ".nvm");
    System.out.println("write " + myDest);
    ScoreIO.write(myDest.toPath(), myScore);
    ++writeCount;
  }

  public static void main(String[] args) {
    JosquinManifest myJosquinManifest = new JosquinManifest();
    myJosquinManifest.clearRenaissance();
    // myJosquinManifest.myJosquinProject.limit = 50;
    myJosquinManifest.visitAll();
    System.out.println("exported " + myJosquinManifest.writeCount);
  }
}

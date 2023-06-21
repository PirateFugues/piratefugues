// code by jph
package usr.vid;

import java.io.File;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import sys.io.FileUtils;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;

enum VideoConcat {
  ;
  static final File root = new File("/media/datahaki/data/TPF_material/matlab");

  static void frames(String myTitle) {
    // File myFileA = ;
    List<File> myList = new LinkedList<>();
    myList.addAll(Arrays.asList(new File(root, myTitle + "a").listFiles()));
    myList.addAll(Arrays.asList(new File(root, myTitle + "b").listFiles()));
    // myList.addAll(Arrays.asList(new File(root, myTitle + "c").listFiles()));
    // ---
    File myDirectory = new File(root, myTitle);
    myDirectory.mkdir();
    int count = 0;
    for (File myFile : myList) {
      File myDest = new File(myDirectory, String.format("t%06d.png", count));
      try {
        FileUtils.copyFileIfDifferent(myFile, myDest);
        System.out.println(myDest);
        ++count;
      } catch (Exception myException) {
        myException.printStackTrace();
      }
    }
  }

  static void scoreConcat(String myTitle) {
    Tag myT0 = Tag.findByTitle(myTitle + "a");
    Tag myT1 = Tag.findByTitle(myTitle + "b");
    System.out.println(myT0);
    System.out.println(myT1);
    Score myScore = ScoreIO.read(myT0);
    myScore.appendScore(ScoreIO.read(myT1));
    Musedata myMusedata = Musedatas.of("user_SchemellisStage");
    System.out.println(myMusedata);
    ScoreIO.write(new File(myMusedata.directory, myTitle + "c.nvm"), myScore);
  }
}

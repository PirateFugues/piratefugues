// code by jph
package usr.vid;

import java.io.File;
import java.util.LinkedList;
import java.util.List;

import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.scr.Score;
import sys.io.FileUtils;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;

enum VideoConcat {
  ;
  static final File root = new File("/media/datahaki/data/TPF_material/matlab");

  static void frames(String myTitle) {
    // File myFileA = ;
    List<File> list = new LinkedList<>();
    list.addAll(List.of(new File(root, myTitle + "a").listFiles()));
    list.addAll(List.of(new File(root, myTitle + "b").listFiles()));
    // myList.addAll(List.of(new File(root, myTitle + "c").listFiles()));
    // ---
    File myDirectory = new File(root, myTitle);
    myDirectory.mkdir();
    int count = 0;
    for (File myFile : list) {
      File myDest = new File(myDirectory, String.format("t%06d.png", count));
      try {
        FileUtils.copyFileIfDifferent(myFile.toPath(), myDest.toPath());
        System.out.println(myDest);
        ++count;
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    }
  }

  static void scoreConcat(String myTitle) {
    Tag tag0 = Tag.findByTitle(myTitle + "a");
    Tag tag1 = Tag.findByTitle(myTitle + "b");
    System.out.println(tag0);
    System.out.println(tag1);
    Score score = TagIO.read(tag0);
    score.appendScore(TagIO.read(tag1));
    Musedata musedata = Musedatas.of("user_SchemellisStage");
    System.out.println(musedata);
    ScoreIO.write(new File(musedata.directory, myTitle + "c.nvm").toPath(), score);
  }
}

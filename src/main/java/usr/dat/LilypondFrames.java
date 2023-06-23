// code by jph
package usr.dat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import sys.io.DeleteDirectoryWrap;
import sys.mat.IntRange;
import tpf.cfg.LocalStatic;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.utl.ext.Lilypond;

class LilypondFrames {
  static final int virtualdub_default_framerate = 10;
  // ---
  final double framerate;
  final Collection<File> collection;
  /** extra seconds at the end */
  double append = 2;

  public LilypondFrames(final Tag myTag) {
    this(myTag, virtualdub_default_framerate);
  }

  public LilypondFrames(final Tag myTag, double framerate) {
    this.framerate = framerate;
    collection = Lilypond.getPageFiles(myTag.title, "png");
    if (collection.isEmpty())
      throw new RuntimeException("no image files found");
  }

  public LilypondFrames(File myFile, double framerate) {
    this.framerate = framerate;
    collection = Arrays.asList(myFile.listFiles());
    Collections.sort((List<File>) collection);
    if (collection.isEmpty())
      throw new RuntimeException("no image files found");
  }

  public void setAppendSeconds(double append) {
    this.append = append;
  }

  public void fromRegularMeasures(Score myScore, int[] myInt) throws IOException {
    double total = 0;
    double[] myDouble = new double[myInt.length];
    int measures = 0;
    int entry = myScore.entry().orElse(0); // trouble for empty?
    double max = myScore.seconds();
    for (int page : IntRange.positive(myInt.length)) {
      total += myScore.seconds(myInt[page] * myScore.measure() - entry);
      myDouble[page] = Math.min(total, max);
      measures += myInt[page];
      entry = 0;
    }
    if (measures != myScore.measures())
      throw new RuntimeException("measure mismatch, score has " + myScore.measures());
    fromSeconds(myDouble);
  }

  /** @param myDouble in seconds
   * @throws IOException */
  public void fromSeconds(double[] myDouble) throws IOException {
    double[] myCopy = new double[myDouble.length];
    System.arraycopy(myDouble, 0, myCopy, 0, myCopy.length);
    myCopy[myCopy.length - 1] += append;
    private_compile(myCopy);
  }

  private void private_compile(double[] array) throws IOException {
    if (array.length != collection.size())
      throw new RuntimeException("array does not match map size");
    int page = 0;
    int frame = 0;
    File directory = new File(LocalStatic.getExportBranch("lilypond"), "frames");
    DeleteDirectoryWrap.of(directory, 0, 10000);
    directory.mkdir();
    for (File file : collection) {
      final double frames = array[page] * framerate;
      System.out.println(String.format("framesplit %8.2f", frames));
      byte[] data = Files.readAllBytes(file.toPath());
      while (frame < Math.round(frames)) {
        Files.write(new File(directory, String.format("a%05d.png", frame)).toPath(), data);
        ++frame;
      }
      ++page;
    }
    // ---
    // double delta = frame - (myScore.seconds() + append) * framerate; // check is not possible because of intro time, and tempo variations
    // if (1 < Math.abs(delta))
    // throw new RuntimeException("frames count mismatch by " + delta);
  }
}

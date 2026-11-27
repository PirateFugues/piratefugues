// code by jph
package usr.dat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import ch.alpine.bridge.math.SI;
import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Array;
import ch.alpine.tensor.red.Min;
import sys.io.DeleteDirectoryWrap;
import sys.mat.IntRange;
import tpf.cfg.ExportStatic;
import tpf.dat.Tag;
import tpf.utl.ext.Lilypond;

class LilypondFrames {
  static final Scalar virtualdub_default_framerate = SI.PER_SECOND.equipWithUnit(10);
  // ---
  final Scalar framerate;
  final Collection<File> collection;
  /** extra seconds at the end */
  double append = 2;

  public LilypondFrames(Tag tag) {
    this(tag, virtualdub_default_framerate);
  }

  public LilypondFrames(Tag tag, Scalar framerate) {
    this.framerate = framerate;
    collection = Lilypond.getPageFiles(tag.title, "png");
    if (collection.isEmpty())
      throw new RuntimeException("no image files found");
  }

  public LilypondFrames(File file, Scalar framerate) {
    this.framerate = framerate;
    collection = Arrays.asList(file.listFiles());
    Collections.sort((List<File>) collection);
    if (collection.isEmpty())
      throw new RuntimeException("no image files found");
  }

  public void setAppendSeconds(double append) {
    this.append = append;
  }

  public void fromRegularMeasures(Score score, int[] myInt) throws IOException {
    Scalar total = SI.SECONDS.zero();
    Tensor myDouble = Array.fill(() -> SI.SECONDS.zero(), myInt.length);
    int measures = 0;
    int entry = score.entry().orElse(0); // trouble for empty?
    Scalar max = score.seconds();
    for (int page : IntRange.positive(myInt.length)) {
      total = total.add(score.seconds(myInt[page] * score.measure() - entry));
      myDouble.set(Min.of(total, max), page);
      measures += myInt[page];
      entry = 0;
    }
    if (measures != score.measures())
      throw new RuntimeException("measure mismatch, score has " + score.measures());
    fromSeconds(myDouble);
  }

  /** @param myDouble in seconds
   * @throws IOException */
  public void fromSeconds(Tensor myDouble) throws IOException {
    Tensor myCopy = myDouble.copy();
    // myCopy[myCopy.length - 1] += append; // FIXME TPF
    private_compile(myCopy);
  }

  private void private_compile(Tensor array) throws IOException {
    if (array.length() != collection.size())
      throw new RuntimeException("array does not match map size");
    int page = 0;
    int frame = 0;
    File directory = new File(ExportStatic.INSTANCE.getExportBranch("lilypond"), "frames");
    try {
      DeleteDirectoryWrap.of(directory.toPath(), 0, 10000);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    directory.mkdir();
    for (File file : collection) {
      Scalar frames = array.Get(page).multiply(framerate);
      System.out.println("framesplit " + frames);
      byte[] data = Files.readAllBytes(file.toPath());
      while (frame < SI.DIMENSIONLESS.intValue(frames)) {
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

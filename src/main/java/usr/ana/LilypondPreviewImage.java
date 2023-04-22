// code by jph
package usr.ana;

import java.io.File;

import tpf.Local;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.ExportOptions;
import tpf.enc.LilypondFormat;
import tpf.eng.mus.Score;
import tpf.utl.ExploreExternal;
import tpf.utl.ext.Lilypond;

/** renders first system
 * configured to omit tempo
 * 
 * title and comment are dropped by invoking the command line option:
 * -dinclude-book-title-preview=#f */
class LilypondPreviewImage {
  private final File myPreviewPng;

  public LilypondPreviewImage(String myTitle, Score myScore, ExportOptions myExportOptions) throws Exception {
    File myDirectory = Local.getInstance().dumpOf(getClass());
    final File myFile;
    {
      float bpm = myScore.bpm;
      myScore.bpm = null;
      myFile = LilypondFormat.putFile(new File(myDirectory, myTitle), myScore, myExportOptions);
      myScore.bpm = bpm;
    }
    Lilypond myLilypond = new Lilypond(myFile);
    myLilypond.png = true;
    myLilypond.preview = true;
    myLilypond.compile();
    myPreviewPng = new File(myDirectory, myTitle + ".preview.png");
    if (!myPreviewPng.exists())
      throw new RuntimeException("missing " + myPreviewPng);
  }

  public boolean moveToFile(File myFile) {
    // System.out.println(image);
    // System.out.println(" \\- " + myFile);
    myFile.delete();
    boolean myBoolean = myPreviewPng.renameTo(myFile);
    return myBoolean;
  }

  public File moveTo(File myDirectory) {
    File myFile = new File(myDirectory, myPreviewPng.getName());
    boolean myBoolean = moveToFile(myFile);
    return myBoolean ? myFile : null;
  }

  public static void main(String[] args) throws Exception {
    Tag myTag = Tag.findByTitle("bwv0853_2");
    Score myScore = ScoreIO.read(myTag);
    LilypondPreviewImage myLilypondPreview = new LilypondPreviewImage(myTag.title, myScore, ExportOptions.natural(myScore));
    ExploreExternal.navigateTo(myLilypondPreview.myPreviewPng);
  }
}

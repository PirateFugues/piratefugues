// code by jph
package usr.ana;

import java.io.File;

import ch.alpine.tensor.Scalar;
import eng.enc.api.ExportOptions;
import eng.enc.ly.LilypondFormat;
import eng.scr.Score;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.utl.ext.Lilypond;

/** renders first system
 * configured to omit tempo
 * 
 * title and comment are dropped by invoking the command line option:
 * -dinclude-book-title-preview=#f */
class LilypondPreviewImage {
  final File previewPng;

  public LilypondPreviewImage(String myTitle, Score myScore, ExportOptions myExportOptions) throws Exception {
    File myDirectory = LocalStatic.dumpOf(getClass());
    final File myFile;
    {
      Scalar bpm = myScore.bpm;
      myScore.bpm = null;
      myFile = LilypondFormat.putFile(new File(myDirectory, myTitle), myScore, myExportOptions);
      myScore.bpm = bpm;
    }
    Lilypond myLilypond = new Lilypond(myFile);
    myLilypond.png = true;
    myLilypond.preview = true;
    myLilypond.compile(GlobalSwitch.GLOBAL.lilypond.toString());
    previewPng = new File(myDirectory, myTitle + ".preview.png");
    if (!previewPng.exists())
      throw new RuntimeException("missing " + previewPng);
  }

  public boolean moveToFile(File myFile) {
    // System.out.println(image);
    // System.out.println(" \\- " + myFile);
    myFile.delete();
    boolean myBoolean = previewPng.renameTo(myFile);
    return myBoolean;
  }

  public File moveTo(File myDirectory) {
    File myFile = new File(myDirectory, previewPng.getName());
    boolean myBoolean = moveToFile(myFile);
    return myBoolean ? myFile : null;
  }
}

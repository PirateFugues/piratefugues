// code by jph
package usr.ana;

import java.io.File;

import ch.alpine.sonata.enc.ly.LilypondParam;
import ch.alpine.sonata.scr.Score;
import tpf.cfg.ExportStatic;
import tpf.cfg.GlobalPtr;
import tpf.utl.ext.Lilypond;

/** renders first system
 * configured to omit tempo
 * 
 * title and comment are dropped by invoking the command line option:
 * -dinclude-book-title-preview=#f */
class LilypondPreviewImage {
  final File previewPng;

  public LilypondPreviewImage(String myTitle, Score myScore, LilypondParam exportOptions) throws Exception {
    File myDirectory = ExportStatic.INSTANCE.dumpOf(getClass());
    File myFile = null; // LilypondFormat.putFile(new File(myDirectory, myTitle), myScore, exportOptions);
    Lilypond myLilypond = new Lilypond(myFile);
    myLilypond.png = true;
    myLilypond.preview = true;
    myLilypond.compile(GlobalPtr.GLOBAL.lilypond.toString());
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

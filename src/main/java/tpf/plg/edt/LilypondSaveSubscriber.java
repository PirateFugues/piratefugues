// code by jph
package tpf.plg.edt;

import java.awt.Dimension;
import java.io.File;

import javax.swing.JComponent;

import sys.DesktopHelper;
import sys.Filename;
import tpf.dat.Exports;
import tpf.dat.Tag;
import tpf.dep.SpinnerLabelOld;
import tpf.enc.Encoding;
import tpf.enc.LilypondFormat;
import tpf.eng.mod.TagModel;
import tpf.eng.sub.SaveSubscriber;

enum PreviewType {
  none, //
  pdf, //
  png, //
  ;
}

class LilypondSaveSubscriber implements SaveSubscriber {
  final TagModel tagModel;
  boolean open_fused = true;
  SpinnerLabelOld<PreviewType> spinnerLabel = new SpinnerLabelOld<>();

  LilypondSaveSubscriber(TagModel tagModel) {
    this.tagModel = tagModel;
    spinnerLabel.setArray(PreviewType.values());
    spinnerLabel.setValue(PreviewType.none);
    spinnerLabel.addSpinnerListener(type -> open_fused = true);
    // ---
    tagModel.saveSubscribers.add(this);
  }

  @Override
  public void save(Tag tag) {
    PreviewType previewType = spinnerLabel.getValue();
    if (!previewType.equals(PreviewType.none))
      new Thread(() -> {
        boolean delete_old = LilypondFormat.delete_old;
        boolean pdf = LilypondFormat.pdf; // buffer
        boolean png = LilypondFormat.png;
        LilypondFormat.delete_old = false;
        switch (previewType) {
        case pdf:
          LilypondFormat.pdf = true;
          LilypondFormat.png = false;
          break;
        case png:
          LilypondFormat.pdf = false;
          LilypondFormat.png = true;
          break;
        default:
          break;
        }
        File dir = Exports.withoutUi(Encoding.LILYPOND, tagModel.myScore, tagModel.sourceTag);
        LilypondFormat.delete_old = delete_old;
        LilypondFormat.pdf = pdf; // restore
        LilypondFormat.png = png;
        if (dir != null && open_fused) {
          open_fused = false;
          System.out.println("open");
          Filename filename = new Filename(new File(dir, dir.getName()));
          DesktopHelper.open(filename.withExtension(previewType.toString()));
        }
      }).start();
  }

  void addToComponentReduced(JComponent jComponent) {
    spinnerLabel.addToComponentReduced(jComponent, new Dimension(70, 28), "lilypond preview");
  }
}

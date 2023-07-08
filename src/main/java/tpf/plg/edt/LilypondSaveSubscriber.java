// code by jph
package tpf.plg.edt;

import javax.swing.JComponent;

import ch.alpine.bridge.swing.SpinnerLabel;
import tpf.dat.Tag;
import tpf.eng.mod.TagModel;
import tpf.eng.sub.SaveSubscriber;

enum PreviewType {
  none,
  pdf,
  png;
}

class LilypondSaveSubscriber implements SaveSubscriber {
  final TagModel tagModel;
  boolean open_fused = true;
  SpinnerLabel<PreviewType> spinnerLabel = SpinnerLabel.of(PreviewType.values());

  LilypondSaveSubscriber(TagModel tagModel) {
    this.tagModel = tagModel;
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
        // boolean delete_old = LilypondPdfFormat.delete_old;
        // boolean pdf = LilypondPdfFormat.pdf; // buffer
        // boolean png = LilypondPdfFormat.png;
        // LilypondPdfFormat.delete_old = false;
        // switch (previewType) {
        // case pdf:
        // LilypondPdfFormat.pdf = true;
        // LilypondPdfFormat.png = false;
        // break;
        // case png:
        // LilypondPdfFormat.pdf = false;
        // LilypondPdfFormat.png = true;
        // break;
        // default:
        // break;
        // }
        // File dir = Exports.withoutUi(Encoding.LILYPOND_PDF, tagModel.myScore, tagModel.sourceTag);
        // LilypondPdfFormat.delete_old = delete_old;
        // LilypondPdfFormat.pdf = pdf; // restore
        // LilypondPdfFormat.png = png;
        // if (dir != null && open_fused) {
        // open_fused = false;
        // System.out.println("open");
        // Filename filename = new Filename(new File(dir, dir.getName()));
        // DesktopHelper.open(filename.withExtension(previewType.toString()));
        // }
      }).start();
  }

  void addToComponentReduced(JComponent jComponent) {
    spinnerLabel.addToComponent(jComponent, "lilypond preview");
  }
}

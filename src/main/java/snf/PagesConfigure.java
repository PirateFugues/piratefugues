package snf;

import java.io.File;

import javax.swing.JComponent;

import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.bridge.ref.util.ObjectProperties;
import eng.scr.Score;
import tpf.cfg.LocalStatic;

public enum PagesConfigure {
  ;
  // TODO TPF resource locator!
  private static final String FILE_EXTENSION = ".properties";

  private static File folder() {
    return LocalStatic.getBranch("pages_properties");
  }

  private static File file(String tag) {
    return new File(folder(), tag + FILE_EXTENSION);
  }

  public static PagesParam pagesParam(String tag, Score score) {
    return ObjectProperties.tryLoad(new PagesParam(score), file(tag));
  }

  public static void show(JComponent jComponent, String tag, Score score) {
    // DialogFieldsEditor dialogFieldsEditor = DialogFieldsEditor.show(jComponent, pagesParam(tag, score), tag.toString());
    // WindowClosed.runs(dialogFieldsEditor, () -> dialogFieldsEditor.getSelection().ifPresent(object -> ObjectProperties.trySave(object, file(tag))));
    DialogFieldsEditor.block(jComponent, pagesParam(tag, score), tag.toString()) //
        .ifPresent(object -> ObjectProperties.trySave(object, file(tag)));
  }
}

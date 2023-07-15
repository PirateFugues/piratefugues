package tpf.pag;

import java.io.File;

import javax.swing.JComponent;

import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.bridge.ref.util.ObjectProperties;
import eng.scr.Score;
import tpf.cfg.LocalStatic;

public class PagesConfigure implements Runnable {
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

  private final String tag;
  private final DialogFieldsEditor dialogFieldsEditor;

  public PagesConfigure(JComponent jComponent, String tag, Score score) {
    this.tag = tag;
    dialogFieldsEditor = DialogFieldsEditor.show(jComponent, pagesParam(tag, score), tag.toString());
  }

  public void show() {
    WindowClosed.runs(dialogFieldsEditor, this);
  }

  @Override
  public void run() {
    dialogFieldsEditor.getSelection().ifPresent(object -> ObjectProperties.trySave(object, file(tag)));
  }
}

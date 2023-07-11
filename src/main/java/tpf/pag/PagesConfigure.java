package tpf.pag;

import java.io.File;

import javax.swing.JComponent;

import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.bridge.ref.util.ObjectProperties;
import tpf.cfg.LocalStatic;
import tpf.dat.Tag;

public class PagesConfigure implements Runnable {
  private static final String FILE_EXTENSION = ".properties";

  private static File folder() {
    return LocalStatic.getBranch("pages_properties");
  }

  private static File file(Tag tag) {
    return new File(folder(), tag + FILE_EXTENSION);
  }

  public static PagesParam pagesParam(Tag tag) {
    return ObjectProperties.tryLoad(new PagesParam(), file(tag));
  }

  private final Tag tag;
  private final DialogFieldsEditor dialogFieldsEditor;

  public PagesConfigure(JComponent jComponent, Tag tag) {
    this.tag = tag;
    dialogFieldsEditor = DialogFieldsEditor.show(jComponent, pagesParam(tag), tag.toString());
  }

  public void show() {
    WindowClosed.runs(dialogFieldsEditor, this);
  }

  @Override
  public void run() {
    dialogFieldsEditor.getSelection().ifPresent(object -> ObjectProperties.trySave(object, file(tag)));
  }
}

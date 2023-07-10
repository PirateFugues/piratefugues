package tpf.pag;

import java.io.File;
import java.util.Optional;

import javax.swing.JComponent;

import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.bridge.ref.util.ObjectProperties;
import tpf.dat.Tag;

public class PagesConfigure implements Runnable {
  public static final String FILE_NAME = "pages.properties";

  public static File file(Tag tag) {
    return new File(Pages.folder(tag), FILE_NAME);
  }

  private final Tag tag;
  private final DialogFieldsEditor dialogFieldsEditor;

  public PagesConfigure(JComponent jComponent, Tag tag) {
    this.tag = tag;
    PagesParam pagesParam = ObjectProperties.tryLoad(new PagesParam(), file(tag));
    dialogFieldsEditor = DialogFieldsEditor.show(jComponent, pagesParam, tag.toString());
  }

  public void show() {
    WindowClosed.runs(dialogFieldsEditor, this);
  }

  @Override
  public void run() {
    Optional<Object> optional = dialogFieldsEditor.getSelection();
    if (optional.isPresent()) {
      Object object = optional.orElseThrow();
      ObjectProperties.trySave(object, file(tag));
    }
  }
}

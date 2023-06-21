// code by jph
package tpf;

import java.awt.Component;
import java.awt.Dimension;
import java.io.File;
import java.util.Arrays;
import java.util.Collection;
import java.util.function.Consumer;

import javax.swing.JFileChooser;
import javax.swing.JMenuItem;
import javax.swing.filechooser.FileFilter;

import sys.Filename;
import tpf.cfg.Local;

// class is almost general except for user dependent manager file:
// use user.home+"/Documents/.ThePirateFugues
public abstract class CommonFileChooser {
  final Collection<String> collection;

  public CommonFileChooser(Collection<String> collection) {
    this.collection = collection;
  }

  private JFileChooser createJFileChooser() {
    JFileChooser jFileChooser = new JFileChooser();
    jFileChooser.setPreferredSize(new Dimension(800, 600));
    jFileChooser.setFileFilter(new FileFilter() {
      @Override
      public String getDescription() {
        return protected_getDescription();
      }

      @Override
      public boolean accept(File file) {
        return file.isDirectory() //
            || collection.contains(new Filename(file).extension().toLowerCase());
      }
    });
    return jFileChooser;
  }

  public final void addActionListenerTo(JMenuItem jMenuItem) {
    jMenuItem.addActionListener(actionEvent -> action(jMenuItem));
  }

  public final void action(Component myComponent) {
    // FIXME TPF cannot be here ! bad design depends on tpf specific
    // ObjProp: 1 file
    Manager manager = Local.GLOBAL.getUserManager(CommonFileChooser.class);
    JFileChooser jFileChooser = createJFileChooser();
    jFileChooser.setCurrentDirectory(new File(manager.getString("Directory", "")));
    if (jFileChooser.showOpenDialog(myComponent) == JFileChooser.APPROVE_OPTION)
      handle(jFileChooser.getSelectedFile());
    File file = jFileChooser.getCurrentDirectory();
    String string = file.toString().replace('\\', '/');
    manager.setProperty("Directory", string);
    manager.manifest();
  }

  abstract void handle(File file);

  abstract String protected_getDescription();

  private static CommonFileChooser of(Collection<String> myCollection, String myDescription, Consumer<File> myConsumer) {
    return new CommonFileChooser(myCollection) {
      @Override
      void handle(File myFile) {
        myConsumer.accept(myFile);
      }

      @Override
      String protected_getDescription() {
        return myDescription;
      }
    };
  }

  public static CommonFileChooser forMidi(Consumer<File> myConsumer) {
    return of(Arrays.asList("mid", "midi"), "MIDI files", myConsumer);
  }

  public static CommonFileChooser forWav(Consumer<File> myConsumer) {
    return of(Arrays.asList("wav"), "Wav files", myConsumer);
  }

  public static CommonFileChooser forMp3(Consumer<File> myConsumer) {
    return of(Arrays.asList("mp3"), "MP3 files", myConsumer);
  }
}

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
import sys.Manager;

// class is almost general except for user dependent manager file:
// use user.home+"/Documents/.ThePirateFugues
public abstract class CommonFileChooser {
  final Collection<String> collection;

  CommonFileChooser(Collection<String> myCollection) {
    this.collection = myCollection;
  }

  private JFileChooser createJFileChooser() {
    JFileChooser myJFileChooser = new JFileChooser();
    myJFileChooser.setPreferredSize(new Dimension(800, 600));
    myJFileChooser.setFileFilter(new FileFilter() {
      @Override
      public String getDescription() {
        return protected_getDescription();
      }

      @Override
      public boolean accept(File file) {
        return file.isDirectory() || collection.contains(new Filename(file).extension().toLowerCase());
      }
    });
    return myJFileChooser;
  }

  public final void addActionListenerTo(JMenuItem myJMenuItem) {
    myJMenuItem.addActionListener(myActionEvent -> action(myJMenuItem));
  }

  public final void action(Component myComponent) {
    // FIXME TPF cannot be here ! bad design depends on tpf specific
    // ObjProp: 1 file
    Manager myManager = Local.getInstance().getUserManager(CommonFileChooser.class);
    JFileChooser myJFileChooser = createJFileChooser();
    myJFileChooser.setCurrentDirectory(new File(myManager.getString("Directory", "")));
    if (myJFileChooser.showOpenDialog(myComponent) == JFileChooser.APPROVE_OPTION)
      handle(myJFileChooser.getSelectedFile());
    File myFile = myJFileChooser.getCurrentDirectory();
    String myString = myFile.toString().replace('\\', '/');
    myManager.setProperty("Directory", myString);
    myManager.manifest();
  }

  abstract void handle(File myFile);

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

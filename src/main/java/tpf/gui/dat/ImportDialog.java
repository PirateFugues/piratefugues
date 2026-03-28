// code by jph
package tpf.gui.dat;

import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.util.Optional;

import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JTextArea;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.Encodings;
import ch.alpine.sonata.enc.ImportFileFilter;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.scr.Score;
import sys.dat.Manager;
import tpf.cfg.LocalStatic;
import tpf.gui.ColorUtil;

class DialogFileFilter extends ImportFileFilter {
  @Override
  public boolean accept(File file) {
    return super.accept(file) || file.isDirectory(); // determines what files are visible in the dialog
  }
}

abstract class ImportDialog implements PropertyChangeListener {
  // ObjProp: window bounds + dimensions
  final Manager manager = LocalStatic.INSTANCE.getUserManager(getClass());
  JTextArea jTextArea = new JTextArea();

  public void show(JComponent jComponent) {
    JFileChooser jFileChooser = new JFileChooser();
    {
      jTextArea.setWrapStyleWord(false);
      jTextArea.setLineWrap(true);
      jTextArea.setWrapStyleWord(true);
      jTextArea.setEditable(false);
      jTextArea.setBackground(ColorUtil.GLOBAL.PANEL);
      jTextArea.setPreferredSize(new Dimension(150, 100));
      jFileChooser.setAccessory(jTextArea);
    }
    jFileChooser.setDialogTitle("Selection of score resource");
    jFileChooser.setPreferredSize(new Dimension(800, 600));
    jFileChooser.setCurrentDirectory(new File(manager.getString("Directory", "")));
    jFileChooser.setFileView(new ImportFileView());
    jFileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
    jFileChooser.setFileFilter(new DialogFileFilter());
    jFileChooser.addPropertyChangeListener(this);
    // ---
    if (jFileChooser.showOpenDialog(jComponent) == JFileChooser.APPROVE_OPTION) {
      manager.clear();
      Dimension myDimension = jFileChooser.getSize();
      manager.setProperty("Dimension", myDimension.width + " " + myDimension.height);
      // ---
      openFileAction(jFileChooser.getSelectedFile());
    }
    manager.setProperty("Directory", jFileChooser.getCurrentDirectory().toString().replace('\\', '/'));
    manager.manifest();
  }

  @Override
  public void propertyChange(PropertyChangeEvent myPropertyChangeEvent) {
    String string = myPropertyChangeEvent.getPropertyName();
    // System.out.println(myString);
    if (string.equals(JFileChooser.SELECTED_FILE_CHANGED_PROPERTY)) {
      File file = (File) myPropertyChangeEvent.getNewValue();
      Optional<Encoding> optional = Encodings.INSTANCE.getEncoding(file.toPath()).filter(Encoding::isImportable);
      if (optional.isPresent())
        new Thread(() -> {
          StringBuilder stringBuffer = new StringBuilder();
          try {
            Score score = ScoreIO.read(file.toPath());
            stringBuffer.append(score.title + '\n');
            if (!score.comment.isEmpty())
              stringBuffer.append(score.comment + '\n');
            stringBuffer.append("voices: " + score.voices() + "\n");
            stringBuffer.append("key: " + score.keySignature + '\n');
            if (score.isKeyModeValid)
              stringBuffer.append("mode: " + score.keyMode() + '\n');
            stringBuffer.append("meter: " + score.getMeter() + "\n");
            stringBuffer.append(score.division + "\n");
          } catch (Exception exception) {
            stringBuffer.append(exception.getMessage());
          }
          jTextArea.setText(stringBuffer.toString());
        }).start();
      else
        jTextArea.setText("");
    }
  }

  protected abstract void openFileAction(File file);
}

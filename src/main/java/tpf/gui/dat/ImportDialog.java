// code by jph
package tpf.gui.dat;

import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;

import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JTextArea;

import sys.col.Colors;
import sys.gui.WindowAncestor;
import tpf.Local;
import tpf.Manager;
import tpf.dat.ImportFileFilter;
import tpf.dat.ScoreIO;
import tpf.eng.mus.Score;

class DialogFileFilter extends ImportFileFilter {
  @Override
  public boolean accept(File file) {
    return super.accept(file) || file.isDirectory(); // determines what files are visible in the dialog
  }
}

abstract class ImportDialog implements PropertyChangeListener {
  // ObjProp: window bounds + dimensions
  final Manager manager = Local.getInstance().getUserManager(getClass());
  JTextArea jTextArea = new JTextArea();

  public void show(JComponent jComponent) {
    JFileChooser jFileChooser = new JFileChooser();
    {
      jTextArea.setWrapStyleWord(false);
      jTextArea.setLineWrap(true);
      jTextArea.setWrapStyleWord(true);
      jTextArea.setEditable(false);
      jTextArea.setBackground(Colors.panel);
      jTextArea.setPreferredSize(new Dimension(150, 100));
      WindowAncestor.movesBy(jTextArea);
      jFileChooser.setAccessory(jTextArea);
    }
    jFileChooser.setDialogTitle("Selection of score resource");
    jFileChooser.setPreferredSize(manager.getDimension("Dimension", new Dimension(800, 600)));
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
      if (ImportFileFilter.static_accept(file))
        new Thread(new Runnable() {
          @Override
          public void run() {
            StringBuilder stringBuffer = new StringBuilder();
            try {
              Score score = ScoreIO.read(file);
              stringBuffer.append(score.title + '\n');
              if (!score.comment.isEmpty())
                stringBuffer.append(score.comment + '\n');
              stringBuffer.append("voices: " + score.voices() + "\n");
              stringBuffer.append("key: " + score.keySignature + '\n');
              if (score.isKeyModeValid)
                stringBuffer.append("mode: " + score.keyMode + '\n');
              stringBuffer.append("meter: " + score.getMeter() + "\n");
              stringBuffer.append(score.division + "\n");
            } catch (Exception myException) {
              stringBuffer.append(myException.getMessage());
            }
            jTextArea.setText(stringBuffer.toString());
          }
        }).start();
      else
        jTextArea.setText("");
    }
  }

  protected abstract void openFileAction(File file);

  static void demo() {
    new ImportDialog() {
      @Override
      protected void openFileAction(File file) {
        System.out.println(file);
      }
    }.show(null);
  }

  public static void main(String[] args) {
    demo();
  }
}

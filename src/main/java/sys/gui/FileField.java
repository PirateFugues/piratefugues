// code by jph
package sys.gui;

import java.awt.Color;
import java.awt.Font;
import java.io.File;
import java.io.FileFilter;
import java.util.Objects;

import javax.swing.JTextField;

public class FileField {
  public static final Color color_fine = new Color(192, 255, 192);
  public static final Color color_nok = new Color(255, 192, 192);
  // ---
  public final JTextField jTextField = new JTextField();
  private final FileFilter fileFilter;

  // TODO TPF design should be so that fileFilter is never null
  public FileField(FileFilter fileFilter) {
    jTextField.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
    this.fileFilter = fileFilter;
    jTextField.addCaretListener(myCaretEvent -> updateGui());
    // myJTextField.addKeyListener(new KeyAdapter() {
    // @Override
    // public void keyTyped(KeyEvent myKeyEvent) {
    // updateGui();
    // }
    //
    // @Override
    // public void keyReleased(KeyEvent myKeyEvent) {
    // updateGui();
    // }
    // });
    // myJTextField.addMouseListener(new MouseAdapter() {
    // @Override
    // public void mouseReleased(MouseEvent myMouseEvent) {
    // updateGui();
    // }
    //
    // @Override
    // public void mousePressed(MouseEvent myMouseEvent) {
    // updateGui();
    // }
    // });
  }

  public void setFile(File file) {
    jTextField.setText(file.toString());
    updateGui();
  }

  public void setText(String string) {
    try {
      jTextField.setText(string);
      File myFile = new File(string);
      setFile(myFile);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    updateGui();
  }

  public boolean isValid() {
    try {
      String string = jTextField.getText();
      File file = new File(string);
      return Objects.isNull(fileFilter) || fileFilter.accept(file);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    return false;
  }

  public void updateGui() {
    jTextField.setBackground(isValid() ? color_fine : color_nok);
  }

  public String getManagerString() {
    return jTextField.getText().replace('\\', '/');
  }
}

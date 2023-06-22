// code by jph
package tpf.gui;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.ScreenRectangles;
import eng.gui.ComponentFactory;
import sys.dat.CharsetGerman;
import sys.gui.WindowAncestor;
import tmp.Manager;
import tpf.cfg.LocalStatic;

public abstract class StringInputDialog {
  // ObjProp: window bounds
  private final Manager manager = LocalStatic.getUserManager(getClass());
  final boolean transparent;
  private final JDialog jDialog;
  JLabel jLabel = new JLabel();
  private JTextField jTextField = new JTextField();

  public StringInputDialog(boolean transparent) {
    this(new JDialog(null, Dialog.ModalityType.MODELESS), transparent);
    jDialog.setLocationByPlatform(false);
    jDialog.setVisible(true);
  }

  public StringInputDialog(String myString, boolean transparent) {
    this(new JDialog(null, Dialog.ModalityType.APPLICATION_MODAL), transparent);
  }

  private StringInputDialog(final JDialog jDialog, boolean transparent) {
    this.jDialog = jDialog;
    jDialog.setLocationByPlatform(false);
    this.transparent = transparent;
    Container container = jDialog.getContentPane();
    container.setLayout(new BorderLayout());
    JPanel jPanel = new JPanel(new GridLayout((transparent ? 1 : 0) + 1, 1));
    jLabel.setOpaque(true);
    if (transparent)
      jPanel.add(jLabel);
    {
      JToolBar jToolBar = ComponentFactory.createJToolBar();
      WindowAncestor.movesBy(jToolBar);
      jToolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
      for (char chr : new char[] { //
          // small German
          '\u00E4', '\u00F6', '\u00FC', //
          // capital German
          '\u00C4', '\u00D6', '\u00DC', //
          // sz
          '\u00DF', //
      })
        addJButton(jToolBar, chr);
      jToolBar.addSeparator();
      {
        JButton jButton = new JButton("auto");
        jButton.setContentAreaFilled(false);
        jButton.setBorder(null);
        jButton.setFocusable(false);
        jButton.setBorderPainted(false);
        jButton.setPreferredSize(new Dimension(30, 16));
        jButton.addActionListener(myActionEvent -> {
          jTextField.setText(CharsetGerman.autoReplaceGerman(jTextField.getText()));
          textAction(jTextField.getText());
        });
        jToolBar.add(jButton);
      }
      jPanel.add(jToolBar);
    }
    container.add("North", jPanel);
    container.add("Center", jTextField);
    jDialog.setUndecorated(transparent);
    jDialog.setIconImage(ComponentFactory.getIcon("icon32/lyrics.png").getImage());
    jDialog.setResizable(false);
    jDialog.setAlwaysOnTop(true);
    jDialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    jDialog.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosed(WindowEvent windowEvent) {
        dialogClosed();
      }
    });
    jTextField.setBorder(null);
    jTextField.addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent keyEvent) {
        switch (keyEvent.getKeyCode()) {
        case 27: // esc
          shutdown();
          break;
        case KeyEvent.VK_UP:
          break;
        case KeyEvent.VK_DOWN:
          textPerformed("");
          break;
        default:
          break;
        }
        // System.out.println("---");
        // System.out.println(myJDialog.getBounds());
        // Rectangle myRectangle = myJDialog.getBounds();
        // myRectangle.x++;
        // myJDialog.isLocationByPlatform()
        // myJDialog.setBounds(myRectangle);
        // System.out.println(myJDialog.getBounds());
      }
    });
    jTextField.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent actionEvent) {
        textPerformed(jTextField.getText());
      }
    });
    jDialog.setBounds( //
        manager.getInteger("Bounds.x", 400), //
        manager.getInteger("Bounds.y", 400), //
        300, 1 * 28 + 18 + 32);
    if (transparent)
      try {
        // AWTUtilities.setWindowOpaque(jDialog, false);
        // AWTUtilities.setWindowOpacity(jDialog, 0.75f);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
  }

  private void textPerformed(String string) {
    Rectangle rectangle = jDialog.getBounds();
    manager.setProperty("Bounds.x", "" + rectangle.x);
    manager.setProperty("Bounds.y", "" + rectangle.y);
    manager.manifest();
    // ---
    textAction(string);
  }

  private void addJButton(JToolBar jToolBar, char myChar) {
    JButton jButton = new JButton("" + myChar);
    jButton.setContentAreaFilled(false);
    jButton.setBorder(null);
    jButton.setFocusable(false);
    jButton.setBorderPainted(false);
    jButton.setPreferredSize(new Dimension(16, 14));
    jButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent actionEvent) {
        int beg = jTextField.getSelectionStart();
        int end = jTextField.getSelectionEnd();
        if (beg < end)
          try {
            String string = jTextField.getText();
            jTextField.setText(string.substring(0, beg) + string.substring(end));
            jTextField.setCaretPosition(beg);
          } catch (Exception exception) {
            exception.printStackTrace();
          }
        try {
          int pos = jTextField.getCaretPosition();
          String string = jTextField.getText();
          jTextField.setText(string.substring(0, pos) + myChar + string.substring(pos));
          jTextField.setCaretPosition(pos + 1);
        } catch (Exception exception) {
          exception.printStackTrace();
        }
      }
    });
    jToolBar.add(jButton);
  }

  public void setLabel(String string) {
    jDialog.setTitle(string);
    jLabel.setText(string);
  }

  public void setText(String string) {
    jTextField.setText(string);
    jTextField.setSelectionStart(0);
    jTextField.setSelectionEnd(string.length());
  }

  public void setPointX(int x) {
    manager.setProperty("Bounds.x", x);
    Rectangle rectangle = jDialog.getBounds();
    System.out.println("get " + jDialog.getBounds());
    rectangle.x = x;
    jDialog.setBounds(rectangle);
    System.out.println("set " + jDialog.getBounds());
  }

  public void requestFocus() {
    jTextField.requestFocus();
  }

  /** @return always return false */
  public boolean showBlocking() {
    jDialog.setVisible(true);
    return false;
  }

  public void shutdown() {
    jDialog.setVisible(false);
    jDialog.dispose();
  }

  public void setPoint(Point point) {
    Rectangle rectangle = jDialog.getBounds();
    // System.out.println("get2 " + myJDialog.getBounds());
    rectangle.setLocation(point);
    rectangle = ScreenRectangles.create().allVisible(rectangle);
    jDialog.setBounds(rectangle);
    // System.out.println("set2 " + myJDialog.getBounds());
  }

  public abstract void textAction(String string);

  public void dialogClosed() {
    // n.a.
  }

  public static void main(String[] args) {
    StringInputDialog stringInputDialog = new StringInputDialog("", false) {
      @Override
      public void textAction(String string) {
        System.out.println("handle STRING " + string);
        shutdown();
      }
    };
    stringInputDialog.setLabel("some text");
    stringInputDialog.setText("assdfaesfue eu");
    if (stringInputDialog.showBlocking()) {
      // void
    }
    System.out.println("blub");
  }
}

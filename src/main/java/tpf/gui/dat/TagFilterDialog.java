// code by jph
package tpf.gui.dat;

import java.awt.Component;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import sys.col.Colors;
import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.mus.Score;

public class TagFilterDialog extends AbstractTagFilterDialog implements TagSelector {
  private Tag tag = null;
  Tag previousTag = null;

  public TagFilterDialog() {
    jTextField.addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent keyEvent) {
        switch (keyEvent.getKeyCode()) {
        case 10: // enter
          if (defaultListModel.size() == 1) {
            jList.setSelectedIndex(0);
            shutdown();
          }
          break;
        case 27: // esc
          setSelectedTag(null);
          shutdown();
          break;
        case 40: // arrow down
          if (!defaultListModel.isEmpty()) {
            jList.setSelectedIndex(0);
            jList.ensureIndexIsVisible(0);
            jList.requestFocusInWindow();
          }
          break;
        default:
          break;
        }
      }

      @Override
      public void keyReleased(KeyEvent keyEvent) {
        updateGui();
      }
    });
    // myJTextField.setOpaque(false);
    jList.setCellRenderer(new ListCellRenderer<Tag>() {
      @Override
      public Component getListCellRendererComponent(JList<? extends Tag> jList, Tag tag, int index, boolean isSelected, boolean cellHasFocus) {
        JLabel jLabel = new JLabel();
        // myJLabel.setText(" " + myTag.myMusedata + " " + myTag.myTitle);
        jLabel.setText(" " + tag);
        if (isSelected) {
          jLabel.setBackground(jList.getSelectionBackground());
          jLabel.setForeground(jList.getSelectionForeground());
          jLabel.setOpaque(true);
        } else //
        if (tag.equals(previousTag)) {
          jLabel.setBackground(Colors.activeItem);
          jLabel.setForeground(jList.getForeground());
          jLabel.setOpaque(true);
        } else {
          jLabel.setBackground(jList.getBackground());
          jLabel.setForeground(jList.getForeground());
        }
        jLabel.setEnabled(jList.isEnabled());
        jLabel.setFont(jList.getFont());
        return jLabel;
      }
    });
    jList.addListSelectionListener(new ListSelectionListener() {
      @Override
      public void valueChanged(ListSelectionEvent myListSelectionEvent) {
        tag = jList.getSelectedValue();
        if (tag == null) {
          jDialog.setTitle(default_title);
          jLabel.setText("");
          jLabel.setIcon(null);
        } else {
          jDialog.setTitle("select " + tag.toString());
          updateToolTip();
        }
      }
    });
    new LazyMouse(new LazyMouseListener() {
      @Override
      public void lazyClicked(MouseEvent myMouseEvent) {
        if (!defaultListModel.isEmpty())
          shutdown();
      }
    }).addListenersTo(jList);
    jDialog.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent myWindowEvent) {
        // invoked when the user attempts to close the window from the window's system menu.
        tag = null;
        shutdown();
      }
    });
  }

  @Override
  protected void protected_updateGui() {
    int count = defaultListModel.getSize();
    tag = count == 1 ? defaultListModel.getElementAt(0) : null;
  }

  @Override
  public Tag getSelectedTag() {
    return tag;
  }

  @Override
  public Musedata getSelectedMusedata() {
    // return getSelectedTag().myMusedata;
    return null;
  }

  @Override
  protected boolean isActionable() {
    return tag != null;
  }

  @Override
  public void setSelectedTag(Tag tag) {
    if (tag == null) {
      jList.clearSelection();
      this.tag = tag;
    } else
      try {
        final int index = defaultListModel.lastIndexOf(tag);
        jList.ensureIndexIsVisible(index);
        // myJList.setSelectedIndex(index);
        previousTag = tag;
      } catch (Exception exception) {
        exception.printStackTrace();
      }
  }

  @Override
  public final void selectionPerformed(Tag tag) {
    throw new RuntimeException();
  }

  private static String getString(Tag tag, Score score) {
    StringBuilder stringBuilder = new StringBuilder();
    stringBuilder.append(score.title);
    stringBuilder.append("\u3000(in " + score.keySignature);
    if (score.isKeyModeValid)
      stringBuilder.append(" " + score.keyMode);
    stringBuilder.append(") a " + score.voices());
    stringBuilder.append("\u3000" + score.comment);
    return stringBuilder.toString();
  }

  private void updateToolTip() {
    new Thread(new Runnable() {
      @Override
      public void run() {
        Tag tag = getSelectedTag();
        if (tag != null)
          try {
            Score score = ScoreIO.read(tag);
            if (tag.equals(getSelectedTag())) {
              jLabel.setIcon(tag.getEncoding().imageIcon);
              jLabel.setText(getString(tag, score));
            }
          } catch (Exception exception) {
            exception.printStackTrace();
          }
      }
    }).start();
  }

  public static void main(String[] args) {
    TagFilterDialog myTagFilterDialog = new TagFilterDialog();
    myTagFilterDialog.showBlocking();
    System.out.println("finished with=" + myTagFilterDialog.getSelectedTag());
  }
}

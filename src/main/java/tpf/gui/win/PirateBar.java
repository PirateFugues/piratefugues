// code by jph
package tpf.gui.win;

import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

import tpf.dat.BaseMusedataVisitor;
import tpf.dat.Musedata;
import tpf.dat.MusedataVisitor;
import tpf.dat.Tag;
import tpf.gui.ColorUtil;

public class PirateBar {
  public final JPanel jPanel = new JPanel(new GridLayout(2, 1));
  JLabel jLabel = new JLabel("", SwingConstants.CENTER);
  JProgressBar jProgressBar = new JProgressBar();

  public PirateBar() {
    jLabel.setForeground(ColorUtil.GLOBAL.PROGRESS_BAR);
    jPanel.add(jLabel);
    // ---
    jProgressBar.setOpaque(false);
    jProgressBar.setMinimum(0);
    jProgressBar.setStringPainted(true);
    jProgressBar.setBorderPainted(false);
    jPanel.add(jProgressBar);
    // ---
    jPanel.setOpaque(false);
    final int width = 139;
    jPanel.setPreferredSize(new Dimension(width, 28));
    // ---
    exitVisitor(); // hides panel
  }

  public MusedataVisitor createMusedataVisitor() {
    return new BaseMusedataVisitor() {
      int count;

      @Override
      public void beforeAll(int total) {
        count = 1; // changed from 0 to 1 so that bar goes to full length when visitor quits
        if (0 < total) {
          jProgressBar.setMaximum(total);
          jProgressBar.setValue(count);
          jPanel.setVisible(true);
        }
      }

      @Override
      public void beforeEach(Musedata musedata) {
        jLabel.setText(musedata.toString());
      }

      @Override
      public void visit(Tag tag) {
        jProgressBar.setString(tag.title);
        jProgressBar.setValue(count);
        ++count;
      }

      @Override
      public void afterAll() {
        exitVisitor();
      }
    };
  }

  private void exitVisitor() {
    jPanel.setVisible(false);
  }
}

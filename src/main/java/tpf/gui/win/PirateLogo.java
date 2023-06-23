// code by jph
package tpf.gui.win;

import java.util.Arrays;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JLabel;

import eng.gui.ComponentFactory;
import tpf.cfg.LocalStatic;
import tpf.dat.BaseMusedataVisitor;
import tpf.dat.MusedataVisitor;

public class PirateLogo {
  public static JLabel create(String iconString0, String string) {
    JLabel jLabel = new JLabel(ComponentFactory.getIcon(iconString0));
    jLabel.setToolTipText(string);
    return jLabel;
  }

  final MeerkatLabel meerkatLabel = new MeerkatLabel();
  JLabel actionLabel = create("cover/pics.tpf_0.png", LocalStatic.getCredits());
  PirateBar pirateBar = new PirateBar();

  public PirateLogo() {
    exitVisitor();
  }

  public List<MusedataVisitor> createMusedataVisitor() {
    return Arrays.asList( //
        pirateBar.createMusedataVisitor(), //
        new BaseMusedataVisitor() {
          @Override
          public void beforeAll(int total) {
            if (0 < total) {
              meerkatLabel.jLabel.setIcon(ComponentFactory.getIcon("cover/meerkat2.png"));
              actionLabel.setVisible(false);
            }
          }

          @Override
          public void afterAll() {
            exitVisitor();
          }
        });
  }

  private void exitVisitor() {
    actionLabel.setVisible(true);
    meerkatLabel.jLabel.setIcon(ComponentFactory.getIcon("cover/meerkat.png"));
  }

  public void addTo(JComponent myJComponent) {
    myJComponent.add(meerkatLabel.jLabel);
    myJComponent.add(actionLabel);
    myJComponent.add(pirateBar.jPanel);
  }
}

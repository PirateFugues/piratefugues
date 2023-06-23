// code by jph
package tpf.gui.win;

import java.util.Arrays;
import java.util.List;

import javax.swing.JComponent;

import eng.gui.ActionLabel;
import eng.gui.ComponentFactory;
import tpf.cfg.LocalStatic;
import tpf.dat.BaseMusedataVisitor;
import tpf.dat.MusedataVisitor;

public class PirateLogo {
  final MeerkatLabel meerkatLabel = new MeerkatLabel();
  ActionLabel actionLabel = new ActionLabel( //
      "cover/pics.tpf_0.png", "cover/pics.tpf_1.png", LocalStatic.getCredits(), LocalStatic.getLink());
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
              actionLabel.jLabel.setVisible(false);
            }
          }

          @Override
          public void afterAll() {
            exitVisitor();
          }
        });
  }

  private void exitVisitor() {
    actionLabel.jLabel.setVisible(true);
    meerkatLabel.jLabel.setIcon(ComponentFactory.getIcon("cover/meerkat.png"));
  }

  public void addTo(JComponent myJComponent) {
    myJComponent.add(meerkatLabel.jLabel);
    myJComponent.add(actionLabel.jLabel);
    myJComponent.add(pirateBar.jPanel);
  }
}

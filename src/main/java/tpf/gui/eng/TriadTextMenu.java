// code by jph
package tpf.gui.eng;

import java.util.List;

import javax.swing.ImageIcon;

import ch.alpine.sonata.tri.TriadText;
import sys.gui.EnumMenu;
import tpf.eng.mod.ScoreModel;

public class TriadTextMenu extends EnumMenu<TriadText> {
  final ScoreModel scoreModel;

  public TriadTextMenu(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    hover = true;
  }

  @Override
  protected List<TriadText> getList() {
    return List.of(TriadText.values());
  }

  @Override
  protected ImageIcon getImageIcon(TriadText triadText) {
    return null;
  }

  @Override
  public void action(TriadText triadText) {
    scoreModel.cadenceModel.triadText = triadText;
    scoreModel.cadenceModel.buildMap();
    scoreModel.cadenceModel.repaintRows();
    scoreModel.requestTickedRepaint();
  }
}

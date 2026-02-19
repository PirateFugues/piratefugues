// code by jph
package tpf.plg.mus;

import java.io.IOException;
import java.io.UncheckedIOException;

import javax.swing.JButton;
import javax.swing.JPanel;

import tpf.dat.BaseMusedataVisitor;
import tpf.dat.MusedataIterator;
import tpf.dat.cad.CadenceStatic;
import tpf.dat.sum.CadenceDatabaseHtml;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ComponentFactory;
import tpf.plg.PanelGrid;
import tpf.plg.Plugin;

class CadenceGrid extends PanelGrid {
  JButton jButtonCadence;
  CadenceStats cadenceStats;

  CadenceGrid(ScoreModel scoreModel) {
    super(1);
    {
      JPanel jPanel = addPanel();
      {
        jButtonCadence = ComponentFactory.createJButton("icon.cmy.png");
        jButtonCadence.setToolTipText("compile cadence database");
        jButtonCadence.addActionListener(myActionEvent -> //
        MusedataIterator.inThread(scoreModel.musedataSet, scoreModel.prependMusedataVisitors( //
            new CadenceStatic(), //
            new BaseMusedataVisitor() {
              @Override
              public void afterAll() {
                scoreModel.cadenceModel.buildMap();
                scoreModel.cadenceModel.updateAll(); // ensures cadence search results are updated
                scoreModel.updateCadenceLabels();
                cadenceStats.jComponent.repaint();
                if (scoreModel.cadenceModel.hasBegOrEndFilter())
                  abstractPlugin.abstractFrame.setPlugin(Plugin.Cadence);
              }
            })));
        jPanel.add(jButtonCadence);
      }
      {
        JButton jButton = ComponentFactory.createJButton("format/icon.html.png");
        jButton.setToolTipText("export statistics to html");
        jButton.addActionListener(myActionEvent -> {
          try {
            new CadenceDatabaseHtml(CadenceStatic.getDatabase()).openAction();
          } catch (IOException e) {
            throw new UncheckedIOException(e);
          }
        });
        jPanel.add(jButton);
      }
      {
        cadenceStats = new CadenceStats(scoreModel);
        jPanel.add(cadenceStats.jComponent);
      }
    }
  }
}

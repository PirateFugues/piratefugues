// code by jph
package tpf.plg.mus;

import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.bridge.swing.SpinnerLabel;
import tpf.dat.can.Canon;
import tpf.dat.can.CanonMenu;
import tpf.eng.mod.TagModel;
import tpf.gui.ComponentFactory;
import tpf.plg.PanelGrid;

class CanonRow extends PanelGrid {
  final SpinnerLabel<Canon> spinnerLabel = SpinnerLabel.of(Canon::allValues);

  CanonRow(MusedataPlugin musedataPlugin) {
    super(1);
    {
      JPanel jPanel = addPanel();
      {
        JButton jButton = ComponentFactory.createJButton("icon.bil8.png");
        jButton.setToolTipText("toggle empty/single selection");
        jButton.addActionListener(myActionEvent -> {
          if (scoreModel.musedataSet.isEmpty()) {
            if (scoreModel instanceof TagModel tagModel)
              scoreModel.musedataSet.add(tagModel.sourceTag.musedata);
          } else
            scoreModel.musedataSet.clear();
          musedataPlugin.updateSelection(scoreModel.musedataSet);
          musedataPlugin.revalidate();
          musedataPlugin.repaint();
        });
        jPanel.add(jButton);
      }
      jPanel.add(ComponentFactory.createSeparator());
      {
        updateGui();
        // ---
        Canon.allValues().stream()//
            .filter(myCanon -> myCanon.musedataSet.equals(musedataPlugin.scoreModel.musedataSet)) //
            .findFirst() //
            .ifPresent(spinnerLabel::setValue);
        // ---
        spinnerLabel.setMenuEnabled(false);
        spinnerLabel.addSpinnerListener(canon -> {
          musedataPlugin.updateSelection(canon.musedataSet);
          musedataPlugin.revalidate();
          musedataPlugin.repaint();
        });
        new LazyMouse(new LazyMouseListener() {
          @Override
          public void lazyClicked(MouseEvent mouseEvent) {
            CanonMenu canonMenu = new CanonMenu() {
              @Override
              public void action(Canon canon) {
                spinnerLabel.setValue(canon);
                spinnerLabel.reportToAll();
                // myScoreModel.myMusedataSet.clear();
                // myScoreModel.myMusedataSet.addAll(myCanon.myMusedataSet);
                // myMusedataPlugin.repaint();
                // mySpinnerLabel.reportToAll();
              }
            };
            // myCanonMenu.set
            canonMenu.south(spinnerLabel, spinnerLabel.getValue());
          }
        }).addListenersTo(spinnerLabel);
        spinnerLabel.addToComponent(jPanel, "");
      }
      {
        JButton jButton = ComponentFactory.createJButton("icon.fsv.png");
        jButton.setToolTipText("save or create new canon");
        jButton.addActionListener(actionEvent -> {
          if (!scoreModel.musedataSet.isEmpty()) {
            int limit = 20;
            StringBuilder stringBuilder = new StringBuilder("Title of canon:");
            scoreModel.musedataSet.stream().limit(limit).forEach(myMusedata -> stringBuilder.append("\n\u3000" + myMusedata.toString()));
            int delta = scoreModel.musedataSet.size() - limit;
            if (0 < delta)
              stringBuilder.append("\n\u3000... (" + delta + " more)");
            Canon value = spinnerLabel.getValue();
            String string = JOptionPane.showInputDialog(null, stringBuilder.toString(), //
                value == null || value.isSynthetic ? "new" + (System.currentTimeMillis() / 1000) : value.toString());
            if (string != null) {
              string = FriendlyFormat.safeFileTitle(string);
              Canon canon = new Canon(string);
              canon.musedataSet.clear();
              canon.musedataSet.addAll(scoreModel.musedataSet);
              canon.manifest();
              updateGui();
              if (!canon.musedataSet.isEmpty())
                spinnerLabel.setValue(canon);
            }
          }
        });
        jPanel.add(jButton);
      }
      {
        JButton jButton = ComponentFactory.createJButton("icon.trs.png");
        jButton.setToolTipText("delete canon [?]");
        jButton.addActionListener(myActionEvent -> {
          boolean isYes = 0 == JOptionPane.showConfirmDialog(null, //
              "Delete canon definition\n\u3000" + spinnerLabel.getValue(), //
              "Unlist canon?", JOptionPane.YES_NO_OPTION);
          if (isYes) {
            spinnerLabel.getValue().delete();
            updateGui();
          }
        });
        jPanel.add(jButton);
      }
    }
  }

  void updateGui() {
    Canon canon = spinnerLabel.getValue();
    List<Canon> list = Canon.allValues();
    spinnerLabel.updatePreferredSize();
    if (canon != null && list.contains(canon))
      spinnerLabel.setValue(canon);
    else //
    if (!list.isEmpty())
      spinnerLabel.setValue(list.get(0));
    spinnerLabel.setEnabled(!list.isEmpty());
  }
}

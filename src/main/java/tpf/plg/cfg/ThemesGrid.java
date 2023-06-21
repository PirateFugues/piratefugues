// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import eng.gui.ComponentFactory;
import tpf.dat.ScoreIO;
import tpf.eng.mod.DisplayConfiguration;
import tpf.eng.mod.ScoreModel;
import tpf.gui.DesignTheme;
import tpf.gui.DesignThemeMenu;
import tpf.gui.DesignThemes;
import tpf.gui.img.StaffTerminators;
import tpf.plg.LayoutUtils;
import tpf.plg.PanelGrid;

public class ThemesGrid extends PanelGrid {
  DesignTheme designTheme_selected = null;

  public ThemesGrid(ScoreModel scoreModel, DisplayGrid displayGrid) {
    super(1);
    // ---
    DisplayConfiguration displayConfiguration = scoreModel.displayConfiguration;
    {
      JPanel jPanel = addPanel();
      {
        JButton jButton = new JButton("Theme");
        jButton.setIcon(ComponentFactory.getIcon("icon.the.png"));
        jButton.setToolTipText("load parameters from design theme");
        jButton.setFocusable(false);
        jButton.setHorizontalAlignment(SwingConstants.LEFT);
        jButton.setMargin(new Insets(0, 0, 0, 0));
        jButton.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
        jButton.setPreferredSize(new Dimension(firstLabelWidth, 28));
        ActionListener actionListener = myActionEvent -> {
          new DesignThemeMenu(designTheme -> {
            displayGrid.implementDesignTheme(designTheme);
            designTheme_selected = designTheme;
          }).south(jButton);
        };
        jButton.addActionListener(actionListener);
        jPanel.add(jButton);
      }
      {
        JButton jButton = LayoutUtils.getJButton("icon.fsv.png");
        jButton.addActionListener(actionEvent -> {
          DesignTheme designTheme = new DesignTheme(); // name not yet assigned
          designTheme.abstractNotation = displayGrid.spinnerAbstractNotation.getValue();
          designTheme.noteFlavor = displayGrid.spinnerNoteFlavor.getValue();
          designTheme.beamType = displayGrid.spinnerBeamType.getValue();
          designTheme.beamSlopeDamping = displayGrid.spinnerDamping.getValue();
          designTheme.lyricsFont = displayGrid.spinnerLyricsFont.getValue();
          String myDefault = designTheme_selected == null ? //
              "new" + (System.currentTimeMillis() / 1000) : designTheme_selected.string;
          String string = JOptionPane.showInputDialog(null, "Title of theme:\n" + designTheme.toGuiString(), myDefault);
          if (string != null) {
            string = ScoreIO.reduce(string);
            designTheme.string = string;
            DesignThemes.write(designTheme);
          }
        });
        jButton.setToolTipText("override or create new design theme");
        jPanel.add(jButton);
      }
      jPanel.add(LayoutUtils.getSeparator());
      {
        String toolTip = "staff terminator";
        displayGrid.spinnerStaffTerminator.addSpinnerListener(myStaffTerminator -> {
          displayConfiguration.staffTerminator = myStaffTerminator;
          scoreModel.requestTickedRepaint();
        });
        displayGrid.spinnerStaffTerminator.setMenuHover(true);
        displayGrid.spinnerStaffTerminator.setList(StaffTerminators.values());
        displayGrid.spinnerStaffTerminator.setValueSafe(displayConfiguration.staffTerminator);
        displayGrid.spinnerStaffTerminator.addToComponentReduced(jPanel, new Dimension(85, 28), toolTip);
      }
    }
  }
}

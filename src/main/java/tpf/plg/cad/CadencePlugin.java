// code by jph
package tpf.plg.cad;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.util.stream.IntStream;

import javax.swing.JButton;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;

import sys.gui.ComponentFactory;
import sys.gui.SpinnerLabel;
import sys.gui.SpinnerListener;
import sys.mat.IntRange;
import tpf.dat.cad.CadenceSheaf;
import tpf.eng.hrm.Theory;
import tpf.plg.PlainPlugin;

public final class CadencePlugin extends PlainPlugin {
  @Override
  public void design(JToolBar jToolBar) {
    // {
    // SpinnerLabel<TriadText> mySpinnerLabel = new SpinnerLabel<TriadText>(myTriadText -> {
    // myScoreModel.myCadenceModel.myTriadText = myTriadText;
    // myScoreModel.myCadenceModel.buildMap();
    // myScoreModel.myCadenceModel.repaintRows();
    // myScoreModel.requestTickedRepaint();
    // });
    // mySpinnerLabel.setArrayReverse(TriadText.values());
    // mySpinnerLabel.setCyclic(true);
    // mySpinnerLabel.setValueSafe(myScoreModel.myCadenceModel.myTriadText);
    // mySpinnerLabel.addToComponentReduced(myJToolBar, new Dimension(65, 28), "chord text");
    // }
    // myJToolBar.addSeparator();
    {
      JToggleButton jToggleButton = ComponentFactory.getJToggleButton("icon.mgn.png", "extended chord suggestions"); // icon.tre.gif
      jToggleButton.setSelected(scoreModel.cadenceModel.extendedSuggestions);
      jToggleButton.addActionListener(myActionEvent -> scoreModel.cadenceModel.extendedSuggestions = jToggleButton.isSelected());
      jToolBar.add(jToggleButton);
    }
    {
      SpinnerLabel<Integer> spinnerLabel = new SpinnerLabel<>();
      {
        SpinnerListener<Integer> spinnerListener = new SpinnerListener<Integer>() {
          @Override
          public void actionPerformed(Integer myInteger) {
            scoreModel.cadenceModel.maxLength = myInteger;
            scoreModel.cadenceModel.updateAll();
          }
        };
        spinnerLabel.addSpinnerListener(spinnerListener);
      }
      spinnerLabel.setStream(IntStream.range(3, CadenceSheaf.maxlength + 1).boxed()); // setStream(IntStream.rangeClosed(3,
                                                                                      // CadenceSheaf.maxlength).boxed());
      spinnerLabel.setValueSafe(scoreModel.cadenceModel.maxLength);
      spinnerLabel.addToComponentReduced(jToolBar, new Dimension(35, 28), "max. length of cadences in search result");
    }
    {
      JButton jButton = new JButton(ComponentFactory.getIcon("icon.wec.png"));
      jButton.setToolTipText("paste from clipboard (EXPERIMENTAL)");
      jButton.addActionListener(actionEvent -> {
        Transferable transferable = Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
        if (transferable != null && transferable.isDataFlavorSupported(DataFlavor.stringFlavor))
          try {
            String string = (String) transferable.getTransferData(DataFlavor.stringFlavor);
            scoreModel.cadenceModel.cadenceFromString(string);
          } catch (Exception exception) {
            exception.printStackTrace();
          }
      });
      jToolBar.add(jButton);
    }
  }

  @Override
  public void designRows() {
    for (@SuppressWarnings("unused")
    int unused : new IntRange(Theory.uniform.size())) {
      CadenceRow cadenceRow = new CadenceRow(scoreModel);
      addAbstractRow(cadenceRow);
      scoreModel.cadenceModel.vector.add(cadenceRow);
    }
    scoreModel.updateCadenceLabels();
  }

  @Override
  public int getSeparatorWidth() {
    return 80;
  }
}

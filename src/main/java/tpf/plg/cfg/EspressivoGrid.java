// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.util.stream.IntStream;

import javax.swing.JPanel;

import ch.alpine.bridge.swing.SpinnerLabel;
import eng.gui.ComponentFactory;
import tpf.eng.mod.AudioModel;
import tpf.plg.LayoutUtils;
import tpf.plg.PanelGrid;

class EspressivoGrid extends PanelGrid {
  EspressivoGrid(AudioModel audioModel) {
    super(4);
    {
      JPanel jPanel = addPanel(); // ---
      {
        String toolTip = "notes with long duration";
        jPanel.add(ComponentFactory.getJLabel("Duration", "icon.wtc.png", toolTip, firstLabelWidth));
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-5, 5).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.duration = myType);
        spinnerLabel.setValue(audioModel.duration);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "duration");
      }
      jPanel.add(LayoutUtils.getSeparator());
      {
        String toolTip = "notes on major beats";
        jPanel.add(ComponentFactory.getJLabel("Division", "icon.drm.png", toolTip, firstLabelWidth));
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-5, 5).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.division = myType);
        spinnerLabel.setValue(audioModel.division);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), toolTip);
      }
      jPanel.add(LayoutUtils.getSeparator());
      {
        jPanel.add(ComponentFactory.getJLabel("Material", "plugin/icon.material.png", "", firstLabelWidth));
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-5, 5).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.dynamicsLibrary = myType);
        spinnerLabel.setValue(audioModel.dynamicsLibrary);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "Library");
      }
    }
    // ---
    {
      JPanel jPanel = addPanel(); // ---
      {
        String toolTip = "pitches that are apart";
        jPanel.add(ComponentFactory.getJLabel("Together", "icon.tsl.png", toolTip, firstLabelWidth));
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-5, 5).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.together = myType);
        spinnerLabel.setValue(audioModel.together);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), toolTip);
      }
      jPanel.add(LayoutUtils.getSeparator());
      {
        jPanel.add(ComponentFactory.getJLabel("Interlock", "icon.nul.png", "", firstLabelWidth));
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-5, 5).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.dynamicsInterlock = myType);
        spinnerLabel.setValue(audioModel.dynamicsInterlock);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "Interlock");
      }
      jPanel.add(LayoutUtils.getSeparator());
      {
        jPanel.add(ComponentFactory.getJLabel("Order1Div", "icon.nul.png", "", firstLabelWidth));
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-5, 5).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.dynamicsOrder1Div = myType);
        spinnerLabel.setValue(audioModel.dynamicsOrder1Div);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "Order1Div");
      }
      // ---
    }
    {
      JPanel jPanel = addPanel(); // ---
      {
        String toolTip = "hepta disrupt";
        jPanel.add(ComponentFactory.getJLabel("Disrupt", "icon.pho.png", toolTip, firstLabelWidth));
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-5, 5).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.heptaDisrupt = myType);
        spinnerLabel.setValue(audioModel.heptaDisrupt);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), toolTip);
      }
      jPanel.add(LayoutUtils.getSeparator());
      {
        String toolTip = "random variation";
        jPanel.add(ComponentFactory.getJLabel("Random", "icon.dcg.png", toolTip, firstLabelWidth));
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(0, AudioModel.randomMax).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.random = myType);
        spinnerLabel.setValue(audioModel.random);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), toolTip);
      }
      jPanel.add(LayoutUtils.getSeparator());
      {
        jPanel.add(ComponentFactory.getJLabel("Coverage", "icon.nul.png", "", firstLabelWidth));
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-5, 5).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.dynamicsCoverage = myType);
        spinnerLabel.setValue(audioModel.dynamicsCoverage);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "coverage");
      }
    }
    {
      JPanel jPanel = addPanel(); // ---
      {
        String toolTip = "tracking";
        jPanel.add(ComponentFactory.getJLabel("Tracking", "condition/icon.Tracking.png", toolTip, firstLabelWidth));
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-5, 5).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.sequenceTracking = myType);
        spinnerLabel.setValue(audioModel.sequenceTracking);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), toolTip);
      }
      // myJPanel.add(LayoutUtils.getSeparator());
      // {
      // String myToolTip = "random variation";
      // myJPanel.add(ComponentFactory.getJLabel("Random", "icon.dcg.png", myToolTip, firstLabelWidth));
      // SpinnerLabel<Integer> mySpinnerLabel = new SpinnerLabel<Integer>(myType -> myAudioModel.random = myType);
      // mySpinnerLabel.setStream(IntStream.rangeClosed(0, AudioModel.randomMax).boxed());
      // mySpinnerLabel.setValueSafe(myAudioModel.random);
      // mySpinnerLabel.addToComponentReduced(myJPanel, new Dimension(20, 28), myToolTip);
      // }
      // myJPanel.add(LayoutUtils.getSeparator());
      // {
      // myJPanel.add(ComponentFactory.getJLabel("Coverage", "icon.nul.png", "", firstLabelWidth));
      // SpinnerLabel<Integer> mySpinnerLabel = new SpinnerLabel<Integer>(myType -> myAudioModel.dynamicsCoverage = myType);
      // mySpinnerLabel.setStream(IntStream.rangeClosed(-5, 5).boxed());
      // mySpinnerLabel.setValueSafe(myAudioModel.dynamicsCoverage);
      // mySpinnerLabel.addToComponentReduced(myJPanel, new Dimension(20, 28), "coverage");
      // }
    }
  }
}

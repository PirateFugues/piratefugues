// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import javax.swing.JButton;
import javax.swing.JPanel;

import ch.alpine.bridge.swing.SpinnerLabel;
import eng.gui.ComponentFactory;
import tpf.eng.mod.DisplayConfiguration;
import tpf.eng.mod.ScoreModel;
import tpf.gui.DesignTheme;
import tpf.gui.eng.AbstractNotation;
import tpf.gui.eng.BeamType;
import tpf.gui.eng.NoteFlavor;
import tpf.gui.img.StaffTerminator;
import tpf.gui.img.StaffTerminators;
import tpf.gui.ttf.LyricsFont;
import tpf.gui.ttf.LyricsFonts;
import tpf.plg.LayoutUtils;
import tpf.plg.PanelGrid;
import tpf.utl.lin.IvoryProgression;
import tpf.utl.lin.ParallelMatcher;
import tpf.utl.lin.SequenceMatcher;

class DisplayGrid extends PanelGrid {
  SpinnerLabel<StaffTerminator> spinnerStaffTerminator = SpinnerLabel.of(StaffTerminators.allValues());
  SpinnerLabel<AbstractNotation> spinnerAbstractNotation = SpinnerLabel.of(AbstractNotation.allValues());
  SpinnerLabel<NoteFlavor> spinnerNoteFlavor = SpinnerLabel.of(NoteFlavor.values());
  SpinnerLabel<BeamType> spinnerBeamType = SpinnerLabel.of(BeamType.values());
  SpinnerLabel<Integer> spinnerDamping = SpinnerLabel.of(IntStream.range(0, 11).boxed().toList());
  SpinnerLabel<LyricsFont> spinnerLyricsFont = SpinnerLabel.of(LyricsFonts.allValues());
  // ---
  JButton jButtonSequence = LayoutUtils.getJButton("icon.lgn.gif"); // ... sequence search

  void implementDesignTheme(DesignTheme designTheme) {
    scoreModel.displayConfiguration.fromDesignTheme(designTheme);
    spinnerAbstractNotation.setValue(designTheme.abstractNotation);
    spinnerNoteFlavor.setValue(designTheme.noteFlavor);
    spinnerBeamType.setValue(designTheme.beamType);
    spinnerDamping.setValue(designTheme.beamSlopeDamping);
    spinnerLyricsFont.setValue(designTheme.lyricsFont);
    // ---
    scoreModel.requestTickedRepaint();
  }

  DisplayGrid(ScoreModel scoreModel) {
    super(5);
    // ---
    this.scoreModel = scoreModel;
    DisplayConfiguration displayConfiguration = scoreModel.displayConfiguration;
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "notation engine";
        jPanel.add(ComponentFactory.getJLabel("Engine", "icon.flt.png", toolTip, firstLabelWidth));
        {
          spinnerAbstractNotation.addSpinnerListener(abstractNotation -> {
            scoreModel.displayConfiguration.abstractNotation = abstractNotation;
            scoreModel.requestTickedRepaint();
          });
          spinnerAbstractNotation.setValue(scoreModel.displayConfiguration.abstractNotation);
          spinnerAbstractNotation.setMenuHover(true);
          spinnerAbstractNotation.addToComponentReduced(jPanel, new Dimension(110, 28), toolTip);
        }
      }
      // {
      // SpinnerLabel<Integer> mySpinnerLabel = new SpinnerLabel<Integer>(myType -> {
      // myScoreModel.myDisplayConfiguration.myLilyFontSize = myType;
      // myScoreModel.requestTickedRepaint();
      // });
      // mySpinnerLabel.setStream(IntStream.rangeClosed(20, 64).boxed());
      // mySpinnerLabel.setValueSafe(myScoreModel.myDisplayConfiguration.myLilyFontSize);
      // mySpinnerLabel.addToComponentReduced(myJPanel, new Dimension(20, 28), "notation font
      // size");
      // }
      jPanel.add(LayoutUtils.getSeparator());
      {
        String toolTip = "note apparel";
        jPanel.add(ComponentFactory.getJLabel("Era", "icon.cak.png", toolTip, 55));
        {
          spinnerNoteFlavor.addSpinnerListener(myRenderType -> {
            displayConfiguration.noteFlavor = myRenderType;
            scoreModel.requestTickedRepaint();
          });
          spinnerNoteFlavor.setValue(displayConfiguration.noteFlavor);
          spinnerNoteFlavor.setMenuHover(true);
          spinnerNoteFlavor.addToComponentReduced(jPanel, new Dimension(70, 28), toolTip);
        }
      }
    }
    // ---
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Beams", "icon.bea.png", null, firstLabelWidth));
      {
        spinnerBeamType.addSpinnerListener(myBeamType -> {
          displayConfiguration.beamType = myBeamType;
          scoreModel.requestTickedRepaint();
        });
        spinnerBeamType.setValue(displayConfiguration.beamType);
        spinnerBeamType.setMenuHover(true);
        spinnerBeamType.addToComponentReduced(jPanel, new Dimension(50, 28), "beam type");
      }
      {
        spinnerDamping.addSpinnerListener(type -> {
          displayConfiguration.beamSlopeDamping = type;
          scoreModel.requestTickedRepaint();
        });
        // spinnerDamping.setStream(IntStream.range(0, 11).boxed()); // setStream(IntStream.rangeClosed(0, 10).boxed());
        spinnerDamping.setValue(displayConfiguration.beamSlopeDamping);
        spinnerDamping.setMenuHover(true);
        spinnerDamping.addToComponentReduced(jPanel, new Dimension(20, 28), "slope damping");
      }
      jPanel.add(LayoutUtils.getSeparator());
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(Arrays.asList(0, 1, 2));
        spinnerLabel.addSpinnerListener(myInteger -> {
          displayConfiguration.beamDepth = myInteger;
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setValue(displayConfiguration.beamDepth);
        spinnerLabel.setMenuHover(true);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(30, 28), "beam depth");
      }
      {
        List<Integer> list = Arrays.asList(5, 6, 7, 8);
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(list);
        spinnerLabel.addSpinnerListener(integer -> {
          displayConfiguration.stemHeight = integer;
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setValue(displayConfiguration.stemHeight);
        spinnerLabel.setMenuHover(true);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(30, 28), "stem height");
      }
    }
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Palette", "icon.pal.png", null, firstLabelWidth));
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.range(0, displayConfiguration.palette.length()).boxed().toList());
        spinnerLabel.addSpinnerListener(myInteger -> {
          displayConfiguration.colorOffset = myInteger;
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setValue(displayConfiguration.colorOffset);
        spinnerLabel.setMenuHover(true);
        spinnerLabel.setCyclic(true);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "palette roll");
      }
      jPanel.add(LayoutUtils.getSeparator());
      jPanel.add(ComponentFactory.getJLabel("Contrast", "icon.cwh.png", "adjust hsv", firstLabelWidth));
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.range(0, DisplayConfiguration.COLOR_MAX).boxed().toList());
        spinnerLabel.addSpinnerListener(myInteger -> {
          displayConfiguration.colorSaturation = myInteger;
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setValue(displayConfiguration.colorSaturation);
        spinnerLabel.setMenuHover(true);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(30, 28), "saturation");
      }
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.range(0, DisplayConfiguration.COLOR_MAX).boxed().toList());
        spinnerLabel.addSpinnerListener(myInteger -> {
          displayConfiguration.colorValue = myInteger;
          scoreModel.requestTickedRepaint();
        });
        // setStream(IntStream.rangeClosed(0,
        // DisplayConfiguration.colorMax).boxed());
        spinnerLabel.setValue(displayConfiguration.colorValue);
        spinnerLabel.setMenuHover(true);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(30, 28), "value");
      }
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.range(0, DisplayConfiguration.COLOR_MAX).boxed().toList());
        spinnerLabel.addSpinnerListener(myInteger -> {
          displayConfiguration.colorGradient = myInteger;
          scoreModel.requestTickedRepaint();
        });
        // DisplayConfiguration.colorMax).boxed());
        spinnerLabel.setValue(displayConfiguration.colorGradient);
        spinnerLabel.setMenuHover(true);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "gradient");
      }
    }
    {
      JPanel jPanel = addPanel();
      final String toolTip = "font type for lyrics";
      jPanel.add(ComponentFactory.getJLabel("Lyrics", "icon.ttf.png", toolTip, firstLabelWidth));
      {
        spinnerLyricsFont.addSpinnerListener(lyricsFont -> {
          scoreModel.displayConfiguration.lyricsFont = lyricsFont;
          // mySpinnerLabel.myJLabel.setFont(myLyricsFont.deriveFont(Font.PLAIN, 12));
          scoreModel.requestTickedRepaint();
        });
        // spinnerLyricsFont.setList();
        spinnerLyricsFont.setValue(displayConfiguration.lyricsFont);
        spinnerLyricsFont.setCyclic(false);
        spinnerLyricsFont.setMenuHover(true);
        spinnerLyricsFont.addToComponentReduced(jPanel, new Dimension(170, 28), toolTip);
      }
      // {
      // SpinnerLabel<Integer> mySpinnerLabel = new SpinnerLabel<Integer>(myInteger -> {
      // myDisplayConfiguration.lyricsMagnify = myInteger;
      // myScoreModel.requestTickedRepaint();
      // });
      // mySpinnerLabel.setIterable(new IntRange(10));
      // mySpinnerLabel.setValueSafe(myDisplayConfiguration.lyricsMagnify);
      // mySpinnerLabel.addToComponentReduced(myJPanel, new Dimension(20, 28), "lyrics magnification");
      // }
    }
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Slopes", "icon.lad.png", null, firstLabelWidth));
      {
        SpinnerLabel<List<Integer>> spinnerLabel = SpinnerLabel.of(IvoryProgression.default_list);
        spinnerLabel.addSpinnerListener(list -> {
          scoreModel.ivoryProgression.setDeltaIvoryList(list);
          updateGui();
          scoreModel.fireChange(0, 0);
        });
        spinnerLabel.setValue(scoreModel.ivoryProgression.getDeltaIvoryList());
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(50, 28), "ivory progression");
      }
      jPanel.add(LayoutUtils.getSeparator());
      {
        jButtonSequence.setToolTipText("search for sequences in database");
        jButtonSequence.addActionListener(myActionEvent -> {
          int deltaIvory = scoreModel.ivoryProgression.getDeltaIvoryList().get(0);
          scoreModel.searchThread(new SequenceMatcher(deltaIvory, new int[] { 0, 1 }));
        });
        jPanel.add(jButtonSequence);
      }
      {
        JButton jButtonParallel = LayoutUtils.getJButton("icon.prl.png"); // ... sequence search
        jButtonParallel.setToolTipText("search for parallel perfect intervals in database");
        jButtonParallel.addActionListener(myActionEvent -> {
          // int deltaIvory = myScoreModel.myIvoryProgression.getDeltaIvoryList().get(0);
          scoreModel.searchThread(new ParallelMatcher()); // deltaIvory, new int[] { 0, 1 }
        });
        jPanel.add(jButtonParallel);
      }
    }
    updateGui();
  }

  private void updateGui() {
    jButtonSequence.setEnabled(scoreModel.ivoryProgression.getDeltaIvoryList().size() == 1);
    // ---
    // DesignTheme myDesignTheme = mySpinnerDesignTheme.getValue();
    // List<DesignTheme> myList = DesignTheme.values();
    // mySpinnerDesignTheme.setList(myList);
    // if (myDesignTheme != null && myList.contains(myDesignTheme))
    // mySpinnerDesignTheme.setValueSafe(myDesignTheme);
    // else //
    // if (!myList.isEmpty())
    // mySpinnerDesignTheme.setValueSafe(myList.get(0));
    // mySpinnerDesignTheme.setEnabled(!myList.isEmpty());
  }
}

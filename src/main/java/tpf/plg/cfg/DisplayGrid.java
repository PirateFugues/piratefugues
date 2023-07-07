// code by jph
package tpf.plg.cfg;

import java.util.List;
import java.util.stream.IntStream;

import javax.swing.JButton;
import javax.swing.JPanel;

import ch.alpine.bridge.swing.SpinnerLabel;
import tpf.eng.mod.DisplayConfiguration;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ComponentFactory;
import tpf.gui.DesignTheme;
import tpf.gui.eng.AbstractNotation;
import tpf.gui.eng.BeamType;
import tpf.gui.eng.NoteFlavor;
import tpf.gui.img.StaffTerminator;
import tpf.gui.img.StaffTerminators;
import tpf.gui.ttf.LyricsFont;
import tpf.gui.ttf.LyricsFonts;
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
  JButton jButtonSequence = ComponentFactory.createJButton("icon.lgn.gif"); // ... sequence search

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
        jPanel.add(ComponentFactory.createJLabel("Engine", "icon.flt.png", toolTip, firstLabelWidth));
        {
          spinnerAbstractNotation.addSpinnerListener(abstractNotation -> {
            scoreModel.displayConfiguration.abstractNotation = abstractNotation;
            scoreModel.requestTickedRepaint();
          });
          spinnerAbstractNotation.setValue(scoreModel.displayConfiguration.abstractNotation);
          spinnerAbstractNotation.setMenuHover(true);
          spinnerAbstractNotation.addToComponent(jPanel, toolTip);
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
      jPanel.add(ComponentFactory.createSeparator());
      {
        String toolTip = "note apparel";
        jPanel.add(ComponentFactory.createJLabel("Era", "icon.cak.png", toolTip, 55));
        {
          spinnerNoteFlavor.addSpinnerListener(myRenderType -> {
            displayConfiguration.noteFlavor = myRenderType;
            scoreModel.requestTickedRepaint();
          });
          spinnerNoteFlavor.setValue(displayConfiguration.noteFlavor);
          spinnerNoteFlavor.setMenuHover(true);
          spinnerNoteFlavor.addToComponent(jPanel, toolTip);
        }
      }
    }
    // ---
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.createJLabel("Beams", "icon.bea.png", null, firstLabelWidth));
      {
        spinnerBeamType.addSpinnerListener(myBeamType -> {
          displayConfiguration.beamType = myBeamType;
          scoreModel.requestTickedRepaint();
        });
        spinnerBeamType.setValue(displayConfiguration.beamType);
        spinnerBeamType.setMenuHover(true);
        spinnerBeamType.addToComponent(jPanel, "beam type");
      }
      {
        spinnerDamping.addSpinnerListener(type -> {
          displayConfiguration.beamSlopeDamping = type;
          scoreModel.requestTickedRepaint();
        });
        // spinnerDamping.setStream(IntStream.range(0, 11).boxed()); // setStream(IntStream.rangeClosed(0, 10).boxed());
        spinnerDamping.setValue(displayConfiguration.beamSlopeDamping);
        spinnerDamping.setMenuHover(true);
        spinnerDamping.addToComponent(jPanel, "slope damping");
      }
      jPanel.add(ComponentFactory.createSeparator());
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(List.of(0, 1, 2));
        spinnerLabel.addSpinnerListener(myInteger -> {
          displayConfiguration.beamDepth = myInteger;
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setValue(displayConfiguration.beamDepth);
        spinnerLabel.setMenuHover(true);
        spinnerLabel.addToComponent(jPanel, "beam depth");
      }
      {
        List<Integer> list = List.of(5, 6, 7, 8);
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(list);
        spinnerLabel.addSpinnerListener(integer -> {
          displayConfiguration.stemHeight = integer;
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setValue(displayConfiguration.stemHeight);
        spinnerLabel.setMenuHover(true);
        spinnerLabel.addToComponent(jPanel, "stem height");
      }
    }
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.createJLabel("Palette", "icon.pal.png", null, firstLabelWidth));
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.range(0, displayConfiguration.palette.length()).boxed().toList());
        spinnerLabel.addSpinnerListener(value -> {
          displayConfiguration.colorOffset = value;
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setValue(displayConfiguration.colorOffset);
        spinnerLabel.setMenuHover(true);
        spinnerLabel.setCyclic(true);
        spinnerLabel.addToComponent(jPanel, "palette roll");
      }
      jPanel.add(ComponentFactory.createSeparator());
      jPanel.add(ComponentFactory.createJLabel("Contrast", "icon.cwh.png", "adjust hsv", firstLabelWidth));
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.range(0, DisplayConfiguration.COLOR_MAX).boxed().toList());
        spinnerLabel.addSpinnerListener(myInteger -> {
          displayConfiguration.colorSaturation = myInteger;
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setValue(displayConfiguration.colorSaturation);
        spinnerLabel.setMenuHover(true);
        spinnerLabel.addToComponent(jPanel, "saturation");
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
        spinnerLabel.addToComponent(jPanel, "value");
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
        spinnerLabel.addToComponent(jPanel, "gradient");
      }
    }
    {
      JPanel jPanel = addPanel();
      final String toolTip = "font type for lyrics";
      jPanel.add(ComponentFactory.createJLabel("Lyrics", "icon.ttf.png", toolTip, firstLabelWidth));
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
        spinnerLyricsFont.addToComponent(jPanel, toolTip);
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
      jPanel.add(ComponentFactory.createJLabel("Slopes", "icon.lad.png", null, firstLabelWidth));
      {
        SpinnerLabel<List<Integer>> spinnerLabel = SpinnerLabel.of(IvoryProgression.default_list);
        spinnerLabel.addSpinnerListener(list -> {
          scoreModel.ivoryProgression.setDeltaIvoryList(list);
          updateGui();
          scoreModel.fireChange(0, 0);
        });
        spinnerLabel.setValue(scoreModel.ivoryProgression.getDeltaIvoryList());
        spinnerLabel.addToComponent(jPanel, "ivory progression");
      }
      jPanel.add(ComponentFactory.createSeparator());
      {
        jButtonSequence.setToolTipText("search for sequences in database");
        jButtonSequence.addActionListener(myActionEvent -> {
          int deltaIvory = scoreModel.ivoryProgression.getDeltaIvoryList().get(0);
          scoreModel.searchThread(new SequenceMatcher(deltaIvory, new int[] { 0, 1 }));
        });
        jPanel.add(jButtonSequence);
      }
      {
        JButton jButtonParallel = ComponentFactory.createJButton("icon.prl.png"); // ... sequence search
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

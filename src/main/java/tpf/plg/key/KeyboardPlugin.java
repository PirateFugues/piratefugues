// code by jph
package tpf.plg.key;

import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;

import mid.MidiDevices;
import mid.MidiIn;
import mid.gui.MidiMenu;
import sys.gui.ComponentFactory;
import sys.gui.SpinnerLabel;
import sys.mat.IntRange;
import tpf.eng.Ivory;
import tpf.eng.mod.ClefBoundsModel;
import tpf.eng.mod.VoiceModel;
import tpf.eng.mus.Link;
import tpf.eng.mus.Relation;
import tpf.mid.RelationReceiver;
import tpf.plg.PlainPlugin;

public class KeyboardPlugin extends PlainPlugin {
  RelationReceiver relationReceiver = new RelationReceiver() {
    @Override
    public void process(Relation relation, long myLong) {
      KeyboardModel keyboardModel = scoreModel.keyboardModel;
      switch (relation.link) {
      case LIVE:
        keyboardModel.attemptPress(new Link[] { Link.LIVE, Link.HOLD }, relation.integer0);
        break;
      case KILL:
        keyboardModel.attemptLift(relation.integer0);
        break;
      default:
        break;
      }
    }

    @Override
    public void sustain(boolean sustain, int myInt, long myLong) { // not tested yet
    }
  };

  @Override
  public int getSeparatorWidth() {
    return 42; // 35; // 16
  }

  @Override
  public void design(JToolBar jToolBar) {
    {
      JButton jButton = new JButton(ComponentFactory.getIcon("icon.bnd.png"));
      jButton.setPreferredSize(ComponentFactory.standard_button);
      jButton.setToolTipText("pitchrange from clef of voice");
      jButton.addActionListener(myActionEvent -> {
        for (VoiceModel voiceModel : scoreModel.voiceModelList)
          voiceModel.pitchRange = scoreModel.clefBoundsModel.getPitchRange(voiceModel.voice.clef);
        repaintPluginRows();
        scoreModel.requestTickedRepaint();
      });
      jToolBar.add(jButton);
    }
    // ---
    // bounds by existing notes
    {
      // bounds by midi instrument/organ
      JButton jButton = new JButton(ComponentFactory.getIcon("icon.ctb.png"));
      // myJButton.setPreferredSize(new Dimension(28, 28));
      jButton.setToolTipText("pitchrange from instrument");
      jButton.setEnabled(false);
      // myJButton.addActionListener(myActionEvent -> {
      // for (VoiceModel myVoiceModel : myScoreModel.myVoiceModelList)
      // myVoiceModel.myPitchRange = myVoiceModel.myVoice.myClef.standardRange(myScoreModel.transpose);
      // for (AbstractRow myAbstractRow : myAbstractRowList)
      // myAbstractRow.myJComponent.repaint();
      // myScoreModel.requestTickedRepaint();
      // });
      jToolBar.add(jButton);
    }
    jToolBar.addSeparator();
    // ---
    {
      final JToggleButton jToggleButton = ComponentFactory.getJToggleButton("icon.pla.png", "connect to midi in");
      jToggleButton.setEnabled(false); // TODO TPF
      jToggleButton.addActionListener(actionEvent -> {
        boolean myBoolean = jToggleButton.isSelected();
        try {
          if (myBoolean) {
            // MidiIn.instance.linkTransmitterWith(myRelationReceiver);
          } else
            MidiIn.INSTANCE.resetTransmitter();
        } catch (Exception exception) {
          jToggleButton.setSelected(!myBoolean);
          exception.printStackTrace();
        }
      });
      jToggleButton.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent mouseEvent) {
          jToggleButton.setEnabled(!MidiDevices.getList(MidiIn.INSTANCE, MidiMenu.DEVICES_LIMIT).isEmpty());
        }

        @Override
        public void mouseExited(MouseEvent mouseEvent) {
          jToggleButton.setEnabled(true);
        }
      });
      jToolBar.add(jToggleButton);
    }
    jToolBar.addSeparator();
    {
      SpinnerLabel<Integer> spinnerLabel = new SpinnerLabel<>();
      spinnerLabel.addSpinnerListener(type -> {
        scoreModel.clefBoundsModel.setMargin_ivory(type);
        scoreModel.requestTickedRepaint();
        repaintPluginRows();
      });
      spinnerLabel.setList(ClefBoundsModel.default_margins);
      spinnerLabel.setValueSafe(scoreModel.clefBoundsModel.getMargin_ivory());
      spinnerLabel.addToComponentReduced(jToolBar, new Dimension(50, 28), "bounds");
    }
  }

  @Override
  public void designRows() {
    Ivory ivoryBeg = KeyboardModel.myLo.ivory(); // full span
    Ivory ivoryEnd = KeyboardModel.myHi.ivory();
    // ---
    for (int voice : new IntRange(scoreModel.myScore.voices())) {
      EnvelopeRow envelopeRow = new EnvelopeRow(scoreModel.voiceModelList.get(voice), ivoryBeg, ivoryEnd);
      envelopeRow.keyboardModel = scoreModel.keyboardModel; // style very bad
      envelopeRow.keyboardModel.tastaturSubscribers.add(TastaturSubscriber.repaint(envelopeRow.jComponent));
      addAbstractRow(envelopeRow);
    }
    // ---
    KeyboardRow keyboardRow = new KeyboardRow(ivoryBeg, ivoryEnd);
    keyboardRow.keyboardModel = scoreModel.keyboardModel; // style very bad
    keyboardRow.keyboardModel.tastaturSubscribers.add(TastaturSubscriber.repaint(keyboardRow.jComponent));
    addAbstractRow(keyboardRow);
  }
}

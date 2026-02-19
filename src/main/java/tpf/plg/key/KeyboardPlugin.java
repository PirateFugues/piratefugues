// code by jph
package tpf.plg.key;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;

import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.midkit.MidiDevices;
import ch.alpine.midkit.get.MidiGetPredicate;
import ch.alpine.sonata.Ivory;
import ch.alpine.sonata.Link;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.mid.RelationReceiver;
import ch.alpine.sonata.utl.MidiDevSelection;
import sys.mat.IntRange;
import tpf.eng.mod.ClefBoundsModel;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ComponentFactory;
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
      FieldsEditorParam.GLOBAL.minSize(jButton);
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
      final JToggleButton jToggleButton = ComponentFactory.createJToggleButton("icon.pla.png", "connect to midi in");
      jToggleButton.setEnabled(false); // TODO TPF
      jToggleButton.addActionListener(actionEvent -> {
        boolean myBoolean = jToggleButton.isSelected();
        try {
          if (myBoolean) {
            // MidiIn.instance.linkTransmitterWith(myRelationReceiver);
          } else
            MidiGetPredicate.INSTANCE.resetTransmitter();
        } catch (Exception exception) {
          jToggleButton.setSelected(!myBoolean);
          exception.printStackTrace();
        }
      });
      jToggleButton.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent mouseEvent) {
          jToggleButton.setEnabled(!MidiDevices.getList(MidiGetPredicate.INSTANCE, MidiDevSelection.DEVICES_LIMIT).isEmpty());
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
      SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(ClefBoundsModel.default_margins);
      spinnerLabel.addSpinnerListener(type -> {
        scoreModel.clefBoundsModel.setMargin_ivory(type);
        scoreModel.requestTickedRepaint();
        repaintPluginRows();
      });
      spinnerLabel.setValue(scoreModel.clefBoundsModel.getMargin_ivory());
      spinnerLabel.addToComponent(jToolBar, "bounds");
    }
  }

  @Override
  public void designRows() {
    Ivory ivoryBeg = KeyboardModel.myLo.ivory(); // full span
    Ivory ivoryEnd = KeyboardModel.myHi.ivory();
    // ---
    for (int voice : IntRange.positive(scoreModel.myScore.voices())) {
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

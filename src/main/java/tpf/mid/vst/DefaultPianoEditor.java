// code by jph
package tpf.mid.vst;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.JToolBar;

import eng.mid.MidiLive;
import mid.Midi;
import mid.MidiChannel;
import mid.put.rmi.RuntimeMidiPut;
import sys.gui.ComponentFactory;
import sys.gui.WindowAncestor;
import tpf.dep.Score;
import tpf.dep.SpinnerLabelOld;
import tpf.gui.DecorativePanel;
import tpf.gui.win.MidiChannelSpinner;
import tpf.mid.cho.ChordScore;
import tpf.mid.seq.MidiCompiler;
import tpf.plg.LayoutUtils;

public class DefaultPianoEditor extends VirtualStudioEditor {
  final int rows;

  public DefaultPianoEditor(DefaultPiano defaultPiano, int rows_add) {
    super(defaultPiano);
    // ---
    rows = 5 + rows_add;
    JPanel jPanel = DecorativePanel.create(new GridLayout(rows, 1));
    {
      JToolBar jToolBar = ComponentFactory.createJToolBar();
      WindowAncestor.movesBy(jToolBar);
      jToolBar.setOpaque(false);
      jToolBar.add(ComponentFactory.getJLabel("Chords", "icon.hrp.png", "polyphony for chord playback", 70));
      SpinnerLabelOld<Integer> spinnerLabelOrder = new SpinnerLabelOld<>(myType -> defaultPiano.order = myType);
      spinnerLabelOrder.setList(Arrays.asList(0, 1, 2, 3, 4)); // setStream(IntStream.range(0, 4).boxed());
      spinnerLabelOrder.setValue(defaultPiano.order);
      spinnerLabelOrder.addToComponentReduced(jToolBar, new Dimension(25, 28), "order/polyphony (default is 1)");
      jToolBar.addSeparator();
      // ---
      jToolBar.add(ComponentFactory.getJLabel("Testing", null, "listening settings for test", 45));
      jToolBar.add(ComponentFactory.getJLabel("", "icon.arg.gif", "pitch mean of chords", 16));
      SpinnerLabelOld<Integer> spinnerLabelLevel = new SpinnerLabelOld<>();
      spinnerLabelLevel.setStream(IntStream.range(-12, 13).boxed()); // setStream(IntStream.rangeClosed(-12, 12).boxed());
      spinnerLabelLevel.setValue(0);
      spinnerLabelLevel.addToComponentReduced(jToolBar, new Dimension(35, 28), "pitch mean of chords");
      // ---
      jToolBar.add(ComponentFactory.getJLabel("", "icon.spk.gif", "velocity", 16));
      SpinnerLabelOld<Integer> spinnerLabelVeloc = new SpinnerLabelOld<>();
      List<Integer> list = new ArrayList<>();
      for (int vel = 10; vel <= 125; vel += 5)
        list.add(vel);
      spinnerLabelVeloc.setList(list);
      spinnerLabelVeloc.setValue(65); // System.out.println(Dynamics.mp.velocity);
      spinnerLabelVeloc.addToComponentReduced(jToolBar, new Dimension(40, 28), "velocity");
      {
        JButton jButton = LayoutUtils.getJButton("icon.pls.png");
        jButton.setToolTipText("play scale");
        jButton.addActionListener(actionEvent -> {
          if (RuntimeMidiPut.INSTANCE.getMidiPut().isRunning())
            RuntimeMidiPut.INSTANCE.getMidiPut().stopSequencers();
          else
            try {
              ChordScore chordScore = defaultPiano.createChordScore();
              chordScore.setPitchMean(spinnerLabelLevel.getValue());
              Score score = ChordScore.testScale(chordScore, spinnerLabelVeloc.getValue());
              MidiCompiler.play(score);
            } catch (Exception exception) {
              exception.printStackTrace();
            }
        });
        jToolBar.add(jButton);
      }
      {
        JButton jButton = LayoutUtils.getJButton("icon.pls.png");
        jButton.setToolTipText("play chords");
        jButton.addActionListener(actionEvent -> {
          if (RuntimeMidiPut.INSTANCE.getMidiPut().isRunning())
            RuntimeMidiPut.INSTANCE.getMidiPut().stopSequencers();
          else
            try {
              ChordScore chordScore = defaultPiano.createChordScore();
              chordScore.setPitchMean(spinnerLabelLevel.getValue());
              Score score = ChordScore.testChord(chordScore, spinnerLabelVeloc.getValue());
              MidiCompiler.play(score);
            } catch (Exception exception) {
              exception.printStackTrace();
            }
        });
        jToolBar.add(jButton);
      }
      jPanel.add(jToolBar);
      // ---
    }
    protected_insert(jPanel);
    final JTextField jTextFieldCommand = new JTextField();
    {
      JToolBar jToolBar = ComponentFactory.createJToolBar();
      jToolBar.setOpaque(false);
      {
        jToolBar.add(ComponentFactory.getJLabel("CC", "icon.hmr.gif", "send control change", 70));
        // ---
        MidiChannelSpinner midiChannelSpinner = new MidiChannelSpinner();
        // midiChannelSpinner.setValueSafe(MidiChannel.ch0);
        midiChannelSpinner.addToComponentReduced(jToolBar, "channel");
        // ---
        // ---
        jToolBar.add(jTextFieldCommand);
        JTextField jTextFieldValue = new JTextField();
        jToolBar.add(jTextFieldValue);
        JButton jButton = LayoutUtils.getJButton("icon.nul.png");
        jToolBar.add(jButton);
        ActionListener actionListener = actionEvent -> {
          try {
            int command = Integer.parseInt(jTextFieldCommand.getText().trim());
            int value = Integer.parseInt(jTextFieldValue.getText().trim());
            MidiLive.sendControlChange(midiChannelSpinner.spinnerLabel.getValue().ordinal(), command, value); // 0x7f // channel
          } catch (Exception exception) {
            System.out.println(exception.getMessage());
          }
        };
        jButton.addActionListener(actionListener);
        jButton.setPreferredSize(new Dimension(28, 28));
        jButton.setToolTipText("toggle state");
        // myJButton.setIcon(ComponentFactory.getIcon("icon.nul.png"));
        // ---
        jTextFieldCommand.setPreferredSize(new Dimension(40, 28));
        jTextFieldCommand.addActionListener(actionListener);
        jTextFieldCommand.setToolTipText("command");
        jTextFieldCommand.setText("64");
        // ---
        jTextFieldValue.setPreferredSize(new Dimension(40, 28));
        jTextFieldValue.addActionListener(actionListener);
        jTextFieldValue.setToolTipText("value");
        jTextFieldValue.setText("0");
        // ---
        {
          JSlider jSlider = new JSlider(0, 127, 0);
          jSlider.setToolTipText("set parameter value and send");
          jSlider.addChangeListener(myChangeEvent -> {
            jTextFieldValue.setText("" + jSlider.getValue());
            actionListener.actionPerformed(null);
          });
          jToolBar.add(jSlider);
        }
      }
      jPanel.add(jToolBar);
    }
    {
      JToolBar jToolBar = ComponentFactory.createJToolBar();
      jToolBar.setOpaque(false);
      {
        jToolBar.add(ComponentFactory.getJLabel("Pedals", "icon.nul.png", "send control change", 70));
      }
      {
        JButton jButton = ComponentFactory.getJButton("pedal/pedal_l.small.png", "soft");
        jButton.addActionListener(myActionEvent -> jTextFieldCommand.setText("" + Midi.SOFT_PEDAL));
        jToolBar.add(jButton);
      }
      {
        JButton jButton = ComponentFactory.getJButton("pedal/pedal_m.small.png", "harmonic");
        jButton.addActionListener(myActionEvent -> jTextFieldCommand.setText("" + Midi.HARMONIC_PEDAL));
        jToolBar.add(jButton);
      }
      {
        JButton jButton = ComponentFactory.getJButton("pedal/pedal_m.small.png", "sostenuto");
        jButton.addActionListener(myActionEvent -> jTextFieldCommand.setText("" + Midi.SOSTENUTO_PEDAL));
        jToolBar.add(jButton);
      }
      {
        JButton jButton = ComponentFactory.getJButton("pedal/pedal_r.small.png", "sustain");
        jButton.addActionListener(myActionEvent -> jTextFieldCommand.setText("" + Midi.SUSTAIN_PEDAL));
        jToolBar.add(jButton);
      }
      jPanel.add(jToolBar);
    }
    {
      JToolBar jToolBar = ComponentFactory.createJToolBar();
      jToolBar.setOpaque(false);
      {
        jToolBar.add(ComponentFactory.getJLabel("Bend", "icon.bea.png", "send pitch bend", 70));
        MidiChannelSpinner midiChannelSpinner = new MidiChannelSpinner();
        midiChannelSpinner.spinnerLabel.setValue(MidiChannel.ch0);
        midiChannelSpinner.addToComponentReduced(jToolBar, "channel");
        JTextField jTextFieldValue = new JTextField();
        JButton jButton = LayoutUtils.getJButton("icon.nul.png");
        ActionListener actionListener = myActionEvent -> {
          try {
            int value = Integer.parseInt(jTextFieldValue.getText().trim());
            MidiLive.sendPitchBend(midiChannelSpinner.spinnerLabel.getValue().ordinal(), (short) value); // 0x7f // channel
          } catch (Exception exception) {
            System.out.println(exception.getMessage());
          }
        };
        jButton.addActionListener(actionListener);
        jButton.setPreferredSize(new Dimension(28, 28));
        jButton.setToolTipText("send pitch bend");
        // myJButton.setIcon(ComponentFactory.getIcon("icon.nul.png"));
        // ---
        jTextFieldValue.setPreferredSize(new Dimension(50, 28));
        jTextFieldValue.addActionListener(actionListener);
        jTextFieldValue.setToolTipText("value");
        jTextFieldValue.setText("0");
        // ---
        jToolBar.add(jTextFieldValue);
        jToolBar.add(jButton);
        {
          JSlider jSlider = new JSlider(0, Midi.PITCH_BEND_CENTER * 2 - 1, Midi.PITCH_BEND_CENTER);
          jTextFieldValue.setText("" + jSlider.getValue());
          jSlider.setToolTipText("set pitch bend value and send");
          jSlider.addChangeListener(myChangeEvent -> {
            jTextFieldValue.setText("" + jSlider.getValue());
            actionListener.actionPerformed(null);
          });
          jToolBar.add(jSlider);
        }
      }
      jPanel.add(jToolBar);
    }
    {
      JToolBar jToolBar = ComponentFactory.createJToolBar();
      jToolBar.setOpaque(false);
      {
        jToolBar.add(ComponentFactory.getJLabel("Tune", "icon.tfr.png", "Tune key", 70)); // icon.cho.png
        JSlider jSlider = new JSlider(-Midi.MAX_DETUNE_VALUE, Midi.MAX_DETUNE_VALUE, 0);
        JTextField jTextField = new JTextField();
        JLabel jLabel = new JLabel();
        jLabel.setPreferredSize(new Dimension(60, 28));
        ActionListener actionListener = myActionEvent -> {
          try {
            int pitch = Integer.parseInt(jTextField.getText().trim());
            short value = (short) jSlider.getValue();
            jLabel.setText("" + value);
            MidiLive.sendTuneKey(pitch, value); // 0x7f // channel
          } catch (Exception exception) {
            exception.printStackTrace();
          }
        };
        // ---
        jTextField.setPreferredSize(new Dimension(60, 28));
        jTextField.addActionListener(actionListener);
        jTextField.setToolTipText("pitch offset from middle C");
        jTextField.setText("0");
        jLabel.setText("" + jSlider.getValue());
        jToolBar.add(jTextField);
        jToolBar.add(jLabel);
        {
          jSlider.setToolTipText("set pitch bend value and send");
          jSlider.addChangeListener(myChangeEvent -> actionListener.actionPerformed(null));
          jToolBar.add(jSlider);
        }
      }
      jPanel.add(jToolBar);
    }
    container.add("Center", jPanel);
    // Score myScore = testChord(new CenteredChordScore(0, 1), 64);
  }

  @Override
  Dimension getSize() {
    return new Dimension(450, 60 + rows * 30);
  }

  protected void protected_insert(JPanel myJPanel) {
    // empty by default
  }

  public static void main(String[] args) {
    // MidiLocal.getInstance().configure();
    VirtualStudioEditor.showNonBlocking(VirtualStudios.getDefault());
  }
}

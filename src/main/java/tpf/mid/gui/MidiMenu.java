// code by jph
package tpf.mid.gui;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiSystem;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButtonMenuItem;

import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.bridge.ref.util.ObjectProperties;
import eng.gui.ComponentFactory;
import mid.MidiDevices;
import mid.get.MidiGetPredicate;
import mid.put.MidiPutPredicate;
import mid.put.rmi.RuntimeMidiPut;
import sys.gui.CommonFileChooser;
import sys.gui.CommonFileChooser.FileSelection;
import sys.gui.StandardMenu;
import tpf.ThePirateFugues;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.mid.seq.MidiListings;
import tpf.mid.seq.MidiSafemode;

public class MidiMenu extends StandardMenu {
  /** purpose of maxMidi is to limit matches of type
   * VirMIDI [hw:0,0,0], VirMIDI [hw:0,0,1], ... */
  public static final int DEVICES_LIMIT = 5; // magic const

  public static JButton createJButton() {
    JButton jButton = ComponentFactory.getJButton("icon.mdq.png", "midi configuration");
    jButton.setBackground(Color.gray);
    jButton.addActionListener(myActionEvent -> new MidiMenu().southEast(jButton));
    return jButton;
  }

  @Override
  protected void design(JPopupMenu jPopupMenu) {
    {
      JMenu jMenu = new JMenu("midi out");
      jMenu.setToolTipText("device to receive playback for sound synthesis");
      jMenu.setIcon(ComponentFactory.getIcon("icon.mdp.png"));
      ButtonGroup buttonGroup = new ButtonGroup();
      for (MidiDevice.Info midiDeviceInfo : MidiDevices.getList(MidiPutPredicate.INSTANCE, DEVICES_LIMIT)) {
        JRadioButtonMenuItem jRadioButtonMenuItem = new JRadioButtonMenuItem(midiDeviceInfo.toString());
        jRadioButtonMenuItem.setSelected( //
            midiDeviceInfo.equals(MidiIO.INSTANCE.midiDeviceInfoAutoCloseable_O.getMidiDeviceInfo()));
        jRadioButtonMenuItem.addActionListener(actionEvent -> MidiIO.INSTANCE.setMidiOut(midiDeviceInfo));
        jRadioButtonMenuItem.addActionListener(new ActionListener() {
          @Override
          public void actionPerformed(ActionEvent actionEvent) {
            MidiIO.INSTANCE.setMidiOut(midiDeviceInfo);
          }
        });
        buttonGroup.add(jRadioButtonMenuItem);
        jMenu.add(jRadioButtonMenuItem);
      }
      jMenu.addSeparator();
      {
        JRadioButtonMenuItem jRadioButtonMenuItem = new JRadioButtonMenuItem("(none)");
        jRadioButtonMenuItem.setForeground(new Color(96, 96, 96));
        jRadioButtonMenuItem.setSelected(!MidiIO.INSTANCE.midiDeviceInfoAutoCloseable_O.isAvailable());
        jRadioButtonMenuItem.addActionListener(myActionEvent -> MidiIO.INSTANCE.setMidiOut(null));
        buttonGroup.add(jRadioButtonMenuItem);
        jMenu.add(jRadioButtonMenuItem);
      }
      jPopupMenu.add(jMenu);
    }
    // ---
    {
      JMenu jMenu = new JMenu("midi in");
      jMenu.setToolTipText("not relevant for " + ThePirateFugues.class.getSimpleName());
      jMenu.setIcon(ComponentFactory.getIcon("icon.mdp.png"));
      ButtonGroup buttonGroup = new ButtonGroup();
      for (MidiDevice.Info midiDeviceInfo : MidiDevices.getList(MidiGetPredicate.INSTANCE, DEVICES_LIMIT)) {
        JRadioButtonMenuItem jRadioButtonMenuItem = new JRadioButtonMenuItem(midiDeviceInfo.toString());
        jRadioButtonMenuItem.setSelected( //
            midiDeviceInfo.equals(MidiIO.INSTANCE.midiDeviceInfoAutoCloseable_I.getMidiDeviceInfo()));
        jRadioButtonMenuItem.addActionListener(myActionEvent -> MidiIO.INSTANCE.setMidiIn(midiDeviceInfo));
        buttonGroup.add(jRadioButtonMenuItem);
        jMenu.add(jRadioButtonMenuItem);
      }
      jMenu.addSeparator();
      {
        // myMidiDeviceInfo.equals(MidiIO.getInstance().myMidiDeviceInfoAutoCloseableOut.getMidiDeviceInfo())
        JRadioButtonMenuItem jRadioButtonMenuItem = new JRadioButtonMenuItem("(none)");
        jRadioButtonMenuItem.setForeground(new Color(96, 96, 96));
        jRadioButtonMenuItem.setSelected(!MidiIO.INSTANCE.midiDeviceInfoAutoCloseable_I.isAvailable());
        jRadioButtonMenuItem.addActionListener(myActionEvent -> MidiIO.INSTANCE.setMidiIn(null));
        buttonGroup.add(jRadioButtonMenuItem);
        jMenu.add(jRadioButtonMenuItem);
      }
      jPopupMenu.add(jMenu);
      jMenu.setEnabled(0 < jMenu.getItemCount());
    }
    jPopupMenu.addSeparator();
    // ---
    // File[] myFiles = new File("get", "synth").listFiles(new FilenameFilter() {
    // @Override
    // public boolean accept(File myFile, String myString) {
    // return true; // myString.toLowerCase().endsWith(".rns");
    // }
    // });
    // if (myFiles != null && 0 < myFiles.length) {
    // final JMenu myJMenu = new JMenu("synthesizer");
    // myJMenu.setIcon(ComponentFactory.getIcon("icon.pph.png"));
    // for (File myFile : myFiles) {
    // Filename myFilename = new Filename(myFile);
    // JMenuItem myJMenuItem = new JMenuItem(myFilename.myFile.getName(), ComponentFactory.getIcon("icon." + myFilename.myExtension + ".png"));
    // myJMenuItem.addActionListener(myActionEvent -> DesktopHelper.open(myFile));
    // myJMenu.add(myJMenuItem);
    // }
    // myJPopupMenu.add(myJMenu);
    // myJPopupMenu.addSeparator();
    // }
    // ---
    {
      JMenuItem jMenuItem = new JMenuItem("playback file", ComponentFactory.getIcon("icon.mid.png"));
      jMenuItem.setToolTipText("send midi sequence of file to midi out device");
      jMenuItem.addActionListener(action -> {
        File propFile = new File(LocalStatic.getBranch("properties"), "playmidi.properties");
        FileSelection midiFileSelection = ObjectProperties.tryLoad(new FileSelection(), propFile);
        DialogFieldsEditor dialogFieldsEditor = DialogFieldsEditor.show(jMenuItem, midiFileSelection, "MidiFileSelection");
        WindowClosed.runs(dialogFieldsEditor, () -> {
          if (dialogFieldsEditor.getSelection().isPresent()) {
            File file = midiFileSelection.file;
            if (file.isFile()) {
              ObjectProperties.trySave(midiFileSelection, propFile);
              RuntimeMidiPut.INSTANCE.getMidiPut().stopSequencers();
              try {
                RuntimeMidiPut.INSTANCE.getMidiPut().startSequence(MidiSystem.getSequence(file));
              } catch (Exception exception) {
                exception.printStackTrace();
              }
            }
          }
        });
      });
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("playback file (safemode)", ComponentFactory.getIcon("icon.mis.png"));
      jMenuItem.setToolTipText("without system or sequencer exclusive events");
      CommonFileChooser commonFileChooser = CommonFileChooser.forMidi(file -> {
        try {
          MidiSafemode.defaultExport(file);
          RuntimeMidiPut.INSTANCE.getMidiPut().stopSequencers();
          RuntimeMidiPut.INSTANCE.getMidiPut().startSequence(MidiSafemode.getSequence(file));
        } catch (Exception exception) {
          exception.printStackTrace();
        }
      });
      // };
      commonFileChooser.addActionListenerTo(jMenuItem, LocalStatic.resourceLocator().properties("midi_file_selection"));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("file listing", ComponentFactory.getIcon("icon.mil.png"));
      jMenuItem.setToolTipText("midi event listing as webpage");
      CommonFileChooser commonFileChooser = CommonFileChooser.forMidi(file -> {
        try {
          GlobalSwitch.open(MidiListings.defaultExportHtml(file));
        } catch (Exception exception) {
          exception.printStackTrace();
        }
      });
      // };
      commonFileChooser.addActionListenerTo(jMenuItem, LocalStatic.resourceLocator().properties("midi_file_selection"));
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    jPopupMenu.add(new JMenuItem("close menu", ComponentFactory.getIcon("icon.nop.gif")));
  }
}

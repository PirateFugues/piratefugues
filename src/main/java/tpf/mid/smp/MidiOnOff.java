// code by jph
package tpf.mid.smp;

import java.awt.Font;
import java.util.Objects;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiDevice.Info;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Receiver;
import javax.sound.midi.ShortMessage;

import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.bridge.ref.ann.FieldFuse;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.bridge.ref.util.FieldsEditor;
import ch.alpine.bridge.ref.util.ReflectionMarkers;
import ch.alpine.bridge.swing.LookAndFeels;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.qty.QuantityMagnitude;
import mid.MidiDevices;
import mid.io.put.MidiPutPredicate;

@ReflectionMarker
public class MidiOnOff {
  public Integer inst = 0;
  public Integer pitch = 64;
  public Integer vel = 100;
  public Scalar durat = Quantity.of(1, "s");
  @FieldFuse
  public Boolean play = false;

  public static void main(String[] args) throws Exception {
    ReflectionMarkers.INSTANCE.enableDebugPrint();
    LookAndFeels.LIGHT.updateComponentTreeUI();
    FieldsEditorParam.GLOBAL.textFieldFont = new Font(Font.DIALOG_INPUT, Font.PLAIN, 20);
    FieldsEditorParam.GLOBAL.textFieldFont_override = true;
    // ---
    MidiDevice midiDevice = null;
    for (Info info : MidiDevices.getList(MidiPutPredicate.INSTANCE, 100)) {
      if (info.getName().equals("eX [hw:2,0,0]"))
        midiDevice = MidiSystem.getMidiDevice(info);
    }
    if (Objects.isNull(midiDevice)) {
      System.err.println("not found.");
      return;
    }
    Receiver receiver = midiDevice.getReceiver();
    if (!midiDevice.isOpen())
      midiDevice.open();
    // ---
    MidiOnOff midiOnOff = new MidiOnOff();
    DialogFieldsEditor dialogFieldsEditor = DialogFieldsEditor.show(null, "title", midiOnOff);
    FieldsEditor fieldsEditor = dialogFieldsEditor.fieldsEditor();
    fieldsEditor.addUniversalListener(() -> {
      if (midiOnOff.play) {
        midiOnOff.play = false;
        try {
          receiver.send(new ShortMessage(ShortMessage.PROGRAM_CHANGE, midiOnOff.inst.intValue(), 0), -1); // select piano
          int pitch = midiOnOff.pitch.intValue();
          int vel = midiOnOff.vel.intValue();
          receiver.send(new ShortMessage(ShortMessage.NOTE_ON, 0, pitch, vel), -1);
          Thread.sleep(QuantityMagnitude.SI().in("ms").apply(midiOnOff.durat).number().longValue());
          receiver.send(new ShortMessage(ShortMessage.NOTE_OFF, 0, pitch, 0), -1);
        } catch (Exception e) {
          e.printStackTrace();
        }
      }
    });
    WindowClosed.runs(dialogFieldsEditor, () -> {
      System.out.println("CLOSED");
    });
  }
}

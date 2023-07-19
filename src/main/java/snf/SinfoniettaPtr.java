package snf;

import java.awt.Color;

import tpf.cfg.MidiDevSelection;

public class SinfoniettaPtr {
  public static final SinfoniettaPtr GLOBAL = SinfoniettaRoot.INSTANCE.resourceLocator.tryLoad(new SinfoniettaPtr());
  // ---
  public final MidiDevSelection midiPutSelection = new MidiDevSelection(true);
  public final MidiDevSelection midiGetSelection = new MidiDevSelection(false);
  public Color colorForeground = new Color(0, 96, 255);
  public Color colorBackground = new Color(128 + 64, 192 + 32, 255, 128 + 64);
}

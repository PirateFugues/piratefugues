// code by jph
package tpf.mid.vst;

public class PianoteqPreset extends DefaultPiano {
  private static PianoteqPreset instance = null;

  public static PianoteqPreset getInstance() {
    if (instance == null)
      instance = new PianoteqPreset();
    return instance;
  }

  // ---
  public String preset;
  public int rate = 48000;

  private PianoteqPreset() {
    super("Pianoteq Preset", "pianoteq");
    // ---
    preset = manager.getString("Preset", "Bluethner Studio Recording BA");
    rate = manager.getInteger("rate", rate);
  }

  @Override
  public String getRemark() {
    return preset;
  }

  @Override
  public VirtualStudioEditor createEditor() {
    return new PianoteqPresetEditor(this);
  }

  @Override
  public void manifest() {
    manager.setProperty("Preset", preset);
    manager.setProperty("rate", rate);
    super.manifest();
  }
}

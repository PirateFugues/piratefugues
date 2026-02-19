// code by jph
package tpf.mid.vst;

enum DefaultPianoEditorDemo {
  ;
  public static void main(String[] args) {
    // MidiLocal.getInstance().configure();
    VirtualStudioEditor.showNonBlocking(VirtualStudios.getDefault());
  }
}

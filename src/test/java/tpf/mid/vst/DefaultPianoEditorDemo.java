// code by jph
package tpf.mid.vst;

enum DefaultPianoEditorDemo {
  ;
  static void main() {
    // MidiLocal.getInstance().configure();
    VirtualStudioEditor.showNonBlocking(VirtualStudios.getDefault());
  }
}

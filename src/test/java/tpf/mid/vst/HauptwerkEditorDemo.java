// code by jph
package tpf.mid.vst;

enum HauptwerkEditorDemo {
  ;
  static void main() {
    String string = "Forcalquier";
    // myString = "Velesovo";
    // myString = "Litomysl";
    // myString = "Roquemaure 1690";
    // myString = "Silbermann 1722";
    // myString = "Dutch Harmonium";
    // string = "Monaster";
    VirtualStudioEditor.showNonBlocking(VirtualStudios.fromString(string).orElse(VirtualStudios.getDefault()));
  }
}

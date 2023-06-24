package tpf.mid.vst;

enum HauptwerkEditorDemo {
  ;
  public static void main(String[] args) {
    String string;
    string = "Forcalquier";
    // myString = "Velesovo";
    // myString = "Litomysl";
    // myString = "Roquemaure 1690";
    // myString = "Silbermann 1722";
    // myString = "Dutch Harmonium";
    // string = "Monaster";
    // HauptwerkEditor myHauptwerkEditor = new HauptwerkEditor();
    VirtualStudioEditor.showNonBlocking(VirtualStudios.fromString(string).orElse(VirtualStudios.getDefault()));
  }
}

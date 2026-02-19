// code by jph
package tpf.gui;

enum StringInputDialogDemo {
  ;
  public static void main(String[] args) {
    StringInputDialog stringInputDialog = new StringInputDialog("", false) {
      @Override
      public void textAction(String string) {
        System.out.println("handle STRING " + string);
        shutdown();
      }
    };
    stringInputDialog.setLabel("some text");
    stringInputDialog.setText("assdfaesfue eu");
    if (stringInputDialog.showBlocking()) {
      // void
    }
    System.out.println("blub");
  }
}

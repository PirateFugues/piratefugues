// code by jph
package tpf.gui.dat;

import java.io.File;

enum ImportDialogDemo {
  ;
  public static void main(String[] args) {
    new ImportDialog() {
      @Override
      protected void openFileAction(File file) {
        System.out.println(file);
      }
    }.show(null);
  }
}

// code by jph
package tpf.gui.dat;

import java.io.File;

enum ImportDialogDemo {
  ;
  static void main() {
    new ImportDialog() {
      @Override
      protected void openFileAction(File file) {
        System.out.println(file);
      }
    }.show(null);
  }
}

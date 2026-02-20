// code by jph
package tpf.gui.dat;

enum MultiTagFilterDialogDemo {
  ;
  static void main() {
    MultiTagFilterDialog multiTagFilterDialog = new MultiTagFilterDialog();
    if (multiTagFilterDialog.showBlocking())
      System.out.println("finished with=" + multiTagFilterDialog.getSelectedTags());
  }
}

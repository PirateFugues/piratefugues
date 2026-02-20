// code by jph
package tpf.gui.dat;

enum TagFilterDialogTest {
  ;
  static void main() {
    TagFilterDialog tagFilterDialog = new TagFilterDialog();
    tagFilterDialog.showBlocking();
    System.out.println("finished with=" + tagFilterDialog.getSelectedTag());
  }
}

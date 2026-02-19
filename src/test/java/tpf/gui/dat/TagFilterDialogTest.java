// code by jph
package tpf.gui.dat;

enum TagFilterDialogTest {
  ;
  public static void main(String[] args) {
    TagFilterDialog tagFilterDialog = new TagFilterDialog();
    tagFilterDialog.showBlocking();
    System.out.println("finished with=" + tagFilterDialog.getSelectedTag());
  }
}

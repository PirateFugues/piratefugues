// code by jph
package tpf.gui.dat;

enum MultiTagFilterDialogDemo {
  ;
  public static void main(String[] args) {
    MultiTagFilterDialog multiTagFilterDialog = new MultiTagFilterDialog();
    if (multiTagFilterDialog.showBlocking())
      System.out.println("finished with=" + multiTagFilterDialog.getSelectedTags());
  }
}

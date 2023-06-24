package tpf.gui.dat;

enum TagFilterDialogTest {
  ;
  public static void main(String[] args) {
    TagFilterDialog myTagFilterDialog = new TagFilterDialog();
    myTagFilterDialog.showBlocking();
    System.out.println("finished with=" + myTagFilterDialog.getSelectedTag());
  }
}

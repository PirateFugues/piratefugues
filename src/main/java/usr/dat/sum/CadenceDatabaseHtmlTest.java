// code by jph
package usr.dat.sum;

import tpf.dat.cad.CadenceStatic;
import tpf.dat.sum.CadenceDatabaseHtml;

public class CadenceDatabaseHtmlTest {
  public static void main(String[] args) {
    new CadenceDatabaseHtml(CadenceStatic.getDatabase()).openAction();
  }
}

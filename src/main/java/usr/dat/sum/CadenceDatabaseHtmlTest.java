// code by jph
package usr.dat.sum;

import java.io.IOException;

import tpf.dat.cad.CadenceStatic;
import tpf.dat.sum.CadenceDatabaseHtml;

public class CadenceDatabaseHtmlTest {
  static void main() throws IOException {
    new CadenceDatabaseHtml(CadenceStatic.getDatabase()).openAction();
  }
}

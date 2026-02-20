// code by jph
package usr.gui;

import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.prj.mat.MatchDialog;
import tpf.prj.mat.MatchList;

public class MatchDialogTest {
  static void main() {
    Musedata myMusedata = Musedatas.of("Bach_WellTemperedClavier1");
    MatchDialog.browse(MatchList.fromTagPredicate(tag -> tag.musedata.equals(myMusedata)));
  }
}

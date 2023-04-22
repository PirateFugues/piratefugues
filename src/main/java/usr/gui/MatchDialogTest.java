package usr.gui;

import tpf.dat.Musedata;
import tpf.prj.mat.MatchDialog;
import tpf.prj.mat.MatchList;

public class MatchDialogTest {
  public static void main(String[] args) {
    Musedata myMusedata = Musedata.of("Bach_WellTemperedClavier1");
    MatchDialog.browse(MatchList.fromTagPredicate(myTag -> myTag.musedata.equals(myMusedata)));
  }
}

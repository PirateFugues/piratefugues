// code by jph
package usr.dat.sum;

import java.util.Collection;
import java.util.EnumSet;

import eng.KeyMode;
import eng.Natur;
import tpf.dat.Canon;
import tpf.dat.Musedata;
import tpf.gui.GlobalSwitch;
import tpf.prj.bas.Conditioner;
import tpf.syn.mnt.MomentumReport;

class MomentumReportTest {
  public static void main(String[] args) {
    Collection<Musedata> myCollection = Canon.load(CanonConstants.WellTemperedClavier).musedataSet;
    Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), EnumSet.of(Natur.c), myCollection); // false
    // System.out.println(Conditioner.getInstance().getTrackingBase().myBaseMap.size());
    MomentumReport myTrackingReport = new MomentumReport(Conditioner.getInstance().getMomentumBase().myBaseMap);
    GlobalSwitch.open(myTrackingReport.asHtml());
  }
}

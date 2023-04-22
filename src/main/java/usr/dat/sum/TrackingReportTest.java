// code by jph
package usr.dat.sum;

import java.util.Collection;
import java.util.EnumSet;

import tpf.dat.Canon;
import tpf.dat.Musedata;
import tpf.eng.KeyMode;
import tpf.eng.Natur;
import tpf.gui.GlobalSwitch;
import tpf.prj.bas.Conditioner;
import tpf.syn.trc.TrackingReport;

class TrackingReportTest {
  public static void main(String[] args) {
    Collection<Musedata> myCollection = Canon.load(CanonConstants.WellTemperedClavier).musedataSet;
    Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), EnumSet.of(Natur.c), myCollection); // false
    // System.out.println(Conditioner.getInstance().getTrackingBase().myBaseMap.size());
    TrackingReport myTrackingReport = new TrackingReport(Conditioner.getInstance().getTrackingBase());
    GlobalSwitch.open(myTrackingReport.asHtml());
  }
}

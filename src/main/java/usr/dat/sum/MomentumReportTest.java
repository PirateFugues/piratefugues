// code by jph
package usr.dat.sum;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collection;
import java.util.EnumSet;

import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.Natur;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Musedata;
import tpf.dat.can.Canon;
import tpf.prj.bas.Conditioner;
import tpf.syn.mnt.MomentumReport;

class MomentumReportTest {
  public static void main(String[] args) {
    Collection<Musedata> myCollection = Canon.load(CanonConstants.WellTemperedClavier).musedataSet;
    Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), EnumSet.of(Natur.C), myCollection); // false
    // System.out.println(Conditioner.getInstance().getTrackingBase().myBaseMap.size());
    MomentumReport myTrackingReport = new MomentumReport(Conditioner.getInstance().getMomentumBase().myBaseMap);
    try {
      GlobalSwitch.open(myTrackingReport.asHtml());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}

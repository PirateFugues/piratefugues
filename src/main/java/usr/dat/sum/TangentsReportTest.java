// code by jph
package usr.dat.sum;

import java.util.Collection;
import java.util.EnumSet;

import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.Natur;
import tpf.dat.Musedata;
import tpf.dat.can.Canon;
import tpf.prj.bas.Conditioner;
import tpf.syn.tan.TangentsReport;

class TangentsReportTest {
  public static void main(String[] args) {
    Collection<Musedata> myCollection = Canon.load(CanonConstants.WellTemperedClavier).musedataSet;
    Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), EnumSet.of(Natur.C), myCollection); // false
    TangentsReport myTangentsReport = new TangentsReport(Conditioner.getInstance().tangentsBundle);
    myTangentsReport.toHtml();
    // DesktopHelper.open(myConditionerReport.asHtml());
  }
}

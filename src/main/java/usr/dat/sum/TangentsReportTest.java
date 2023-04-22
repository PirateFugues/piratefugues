// code by jph
package usr.dat.sum;

import java.util.Collection;
import java.util.EnumSet;

import tpf.dat.Canon;
import tpf.dat.Musedata;
import tpf.eng.KeyMode;
import tpf.eng.Natur;
import tpf.prj.bas.Conditioner;
import tpf.syn.tan.TangentsReport;

class TangentsReportTest {
  public static void main(String[] args) {
    Collection<Musedata> myCollection = Canon.load(CanonConstants.WellTemperedClavier).musedataSet;
    Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), EnumSet.of(Natur.c), myCollection); // false
    TangentsReport myTangentsReport = new TangentsReport(Conditioner.getInstance().tangentsBundle);
    myTangentsReport.toHtml();
    // DesktopHelper.open(myConditionerReport.asHtml());
  }
}

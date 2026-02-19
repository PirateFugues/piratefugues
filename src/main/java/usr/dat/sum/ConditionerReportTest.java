// code by jph
package usr.dat.sum;

import java.io.IOException;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

import ch.alpine.sonata.Division;
import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.Natur;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Musedata;
import tpf.dat.can.Canon;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.ConditionerReport;

class ConditionerReportTest {
  public static void main(String[] args) throws IOException {
    Collection<Musedata> myCollection = Canon.load(CanonConstants.WellTemperedClavier).musedataSet;
    Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), EnumSet.of(Natur.C), myCollection); // false
    ConditionerReport myConditionerReport = new ConditionerReport(Conditioner.getInstance());
    System.out.println(myConditionerReport.asString(3, new Division(List.of(12, 6, 2, 1))));
    GlobalSwitch.open(myConditionerReport.asHtml());
  }
}

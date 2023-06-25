// code by jph
package usr.dat.sum;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;

import eng.Division;
import eng.KeyMode;
import eng.Natur;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Musedata;
import tpf.dat.can.Canon;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.ConditionerReport;

class ConditionerReportTest {
  public static void main(String[] args) {
    Collection<Musedata> myCollection = Canon.load(CanonConstants.WellTemperedClavier).musedataSet;
    Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), EnumSet.of(Natur.c), myCollection); // false
    ConditionerReport myConditionerReport = new ConditionerReport(Conditioner.getInstance());
    System.out.println(myConditionerReport.asString(3, new Division(Arrays.asList(12, 6, 2, 1))));
    GlobalSwitch.open(myConditionerReport.asHtml());
  }
}

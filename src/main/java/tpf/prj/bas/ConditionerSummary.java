// code by jph
package tpf.prj.bas;

public class ConditionerSummary {
  public final JointBaseSummary myOrder0RawBaseSummary;
  public final DivisionBaseSummary myOrder1DivBaseSummary;
  public final TrackingBaseSummary myTrackingBaseSummary;
  public final MomentumBaseSummary myMomentumBaseSummary;

  public ConditionerSummary(Conditioner myConditioner) {
    myOrder0RawBaseSummary = new JointBaseSummary(myConditioner.getOrder0RawBase());
    myOrder1DivBaseSummary = new DivisionBaseSummary(myConditioner.getOrder1DivBase());
    myTrackingBaseSummary = new TrackingBaseSummary(myConditioner.getTrackingBase());
    myMomentumBaseSummary = new MomentumBaseSummary(myConditioner.getMomentumBase());
  }
}

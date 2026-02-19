// code by jph
package tpf.prj;

import java.util.Collections;
import java.util.Map.Entry;
import java.util.NavigableMap;

import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.prj.bol.Projection;
import ch.alpine.sonata.prj.bol.ScoreImages;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.TrackingBase;
import tpf.syn.trc.TrackingCurve;
import tpf.syn.trc.TrackingUtils;

/** depends on ticks and voice; different from other {@link Projection} */
public final class TrackingProjection extends ScoreEntryProjection<Integer> {
  /** for display only */
  public NavigableMap<ScoreEntry, TrackingCurve> curveMap = Collections.emptyNavigableMap();

  @Override
  protected void protected_update(ScoreImages scoreImages, int beg, int end) {
    if (scoreImages.isAbsolute()) {
      final int maxlength = projectionAttributes.tracking_maxlength;
      curveMap = TrackingUtils.project(scoreImages.scoreArray, maxlength); // ok
      // System.out.println("update tracking with "+length);
      // ---
      navigableMap.clear(); // this is not proper but ensures that nothing remains from previous pass
      TrackingBase trackingBase = Conditioner.getInstance().getTrackingBase();
      for (Entry<ScoreEntry, TrackingCurve> entry : curveMap.entrySet())
        navigableMap.put(entry.getKey(), orElse0(trackingBase.getMap(maxlength).get(entry.getValue())));
    } else {
      new RuntimeException().printStackTrace();
    }
  }

  @Override
  public boolean pass() {
    // check that projection is correctly applied during tower building
    if (0 < navigableMap.size())
      throw new RuntimeException();
    return true;
  }

  @Override
  public boolean pass(int ticks) {
    return pass();
  }

  @Override
  public int getInteger(ScoreEntry scoreEntry) {
    return orElse0(navigableMap.get(scoreEntry));
  }

  private static int orElse0(Integer myInteger) {
    return myInteger == null ? 0 : myInteger;
  }
}

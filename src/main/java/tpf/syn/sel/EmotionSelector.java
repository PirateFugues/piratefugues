// code by jph
package tpf.syn.sel;

import java.awt.Point;

import tpf.prj.cmp.Rating;

public class EmotionSelector extends ParetoSelector {
  public final StatusSelector statusSelector;
  /** holds location to */
  public Emoticon emoticon = new Emoticon();

  public EmotionSelector(StatusSelector statusSelector) {
    this.statusSelector = statusSelector;
    emoticon.valence = manager.getDouble("valence", 0);
    emoticon.arousal = manager.getDouble("arousal", 0);
    updateWeights();
  }

  public void setReference(Point point, double size) {
    emoticon.setLocation(point, size);
    updateWeights();
  }

  @Override
  public boolean canEditWeights() {
    return false;
  }

  @Override
  public void updateWeights() {
    // ineffective when status selector is empty
    // double[] myDouble = statusSelector.shepardInterpolation.weights(statusSelector.list, emoticon);
    for (Rating rating : Rating.values()) {
      double sum = 0;
      int count = 0;
      for (Emoticon status : statusSelector.list) {
        sum += status.map.get(rating) * 0.3; // myDouble[count];
        ++count;
      }
      emoticon.map.put(rating, sum);
    }
    weights.putAll(emoticon.map);
  }

  @Override
  public void manifest() {
    manager.setProperty("valence", "" + emoticon.valence);
    manager.setProperty("arousal", "" + emoticon.arousal);
    manager.manifest();
  }

  @Override
  public Selector getSelector() {
    return Selector.EMOTION;
  }
}

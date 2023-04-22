// code by jph
package tpf.syn.sel;

import java.util.EnumMap;
import java.util.Map;

import tpf.eng.sub.SelectorSubscriber;
import tpf.eng.sub.SubscriberList;

public class SelectorModel {
  // design not so good, parameters are static
  public Map<Selector, WeightedSelector> map = new EnumMap<>(Selector.class);
  public Selector activeSelector = Selector.CONFIG;
  public SubscriberList<SelectorSubscriber> selectorSubscribers = new SubscriberList<>();

  public SelectorModel() {
    add(new ConfigSelector());
    StatusSelector statusSelector = new StatusSelector();
    add(statusSelector);
    add(new EmotionSelector(statusSelector));
    add(new RandomBestSelector());
  }

  private void add(WeightedSelector weightedSelector) {
    map.put(weightedSelector.getSelector(), weightedSelector);
  }

  public WeightedSelector getActiveSelector() {
    return map.get(activeSelector);
  }

  public void manifest() {
    for (WeightedSelector weightedSelector : map.values())
      weightedSelector.manifest();
  }

  public final void setActive(Selector selector) {
    activeSelector = selector;
    getActiveSelector().updateWeights();
    selectorSubscribers.forEach(SelectorSubscriber::weightsChanged);
  }
}

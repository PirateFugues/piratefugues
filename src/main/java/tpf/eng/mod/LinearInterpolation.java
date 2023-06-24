// code by jph
package tpf.eng.mod;

import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.TreeMap;

// TODO TPF substitute!
class LinearInterpolation {
  public NavigableMap<Double, Double> navigableMap = new TreeMap<>();
  public Double loAlt = null;
  public Double hiAlt = null;

  public void put(double key, double value) {
    navigableMap.put(key, value);
  }

  public double get(double key) throws NullPointerException {
    if (navigableMap.containsKey(key))
      return navigableMap.get(key);
    Entry<Double, Double> lo = navigableMap.lowerEntry(key);
    if (lo == null)
      return loAlt;
    Entry<Double, Double> hi = navigableMap.higherEntry(key);
    if (hi == null)
      return hiAlt;
    double lam = (key - lo.getKey()) / (hi.getKey() - lo.getKey());
    return hi.getValue() * lam + lo.getValue() * (1 - lam);
  }
}

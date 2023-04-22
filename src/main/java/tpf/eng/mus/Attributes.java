// code by jph
package tpf.eng.mus;

import java.io.Serializable;

import tpf.syn.Inlay;

/** comparable for alignment of {@link Inlay} */
public class Attributes implements Comparable<Attributes>, Serializable {
  private final int index;
  /** 7-bits: 0 ... 127 */
  public int velocity = 0;

  public Attributes(int index) {
    this.index = index;
  }

  public Attributes() {
    this(-1);
  }

  public boolean isAppended() {
    return 0 <= index;
  }

  /** @return index of torrent with attributes in repertoire */
  public int getIndex() {
    return index;
  }

  @Override
  public int compareTo(Attributes attributes) {
    return Integer.compare(index, attributes.index);
  }
}

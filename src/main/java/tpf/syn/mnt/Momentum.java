// code by jph
package tpf.syn.mnt;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import ch.alpine.sonata.tri.Triad;
import sys.mat.IntRange;

/** 55^3 == 166375 */
public class Momentum implements Comparable<Momentum> {
  private static final int offset = 3; // WTF arbitrary choice just for fun
  private final int code;

  public Momentum(List<Triad> list) {
    ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[4]);
    for (Triad triad : list)
      byteBuffer.put((byte) (triad.ordinal() + offset));
    code = byteBuffer.getInt(0);
  }

  public List<Triad> getList() {
    ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[4]);
    byteBuffer.putInt(code);
    byteBuffer.position(0);
    List<Triad> list = new ArrayList<>();
    for (@SuppressWarnings("unused")
    int __ : IntRange.positive(4)) {
      int index = byteBuffer.get() & 0xff;
      if (index == 0)
        break;
      list.add(Triad.values()[index - offset]);
    }
    return list;
  }

  @Override
  public String toString() {
    return String.format("%08x", code);
  }

  @Override
  public boolean equals(Object object) {
    Momentum momentum = (Momentum) object;
    return code == momentum.code;
  }

  @Override
  public int hashCode() {
    return code >> 8;
  }

  @Override
  public int compareTo(Momentum momentum) {
    return Integer.compare(code, momentum.code);
  }
}

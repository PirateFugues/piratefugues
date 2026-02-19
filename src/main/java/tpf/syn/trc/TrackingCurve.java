// code by jph
package tpf.syn.trc;

import java.nio.ByteBuffer;
import java.util.LinkedList;
import java.util.List;
import java.util.RandomAccess;

import ch.alpine.sonata.DodecatonicScale;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Tone;
import ch.alpine.tensor.ext.Lists;

/** absolute pitch mod12
 * 
 * relevant for the tracking condition in tower building
 * 
 * pure offset: total 77457 set 20802 (at least 2 occ 8770)
 * mod offset: total 77457 set 12003 (at least 2 occ 6191) */
public class TrackingCurve implements Comparable<TrackingCurve> {
  /** shift of pitch in oder to use code for sort */
  private static int offset = 128;
  // ---
  /** highest bits/MSB encode 1st pitch mod 12
   * then the following notes */
  private final long code;

  /** @param list does not have to be {@link RandomAccess}
   * @return */
  private static long getCode(List<Integer> list) {
    ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[8]);
    /** MSB of code, the 4 MST bits are always 0 */
    int prev = list.get(0);
    byteBuffer.put((byte) Math.floorMod(prev, 12));
    for (int next : Lists.rest(list)) {
      byte value = (byte) (next - prev + offset);
      byteBuffer.put(value);
      prev = next;
    }
    return byteBuffer.getLong(0);
  }

  /** @param list with pitch sequence of length up to 8 */
  TrackingCurve(List<Integer> list) {
    this(getCode(list));
  }

  private TrackingCurve(long code) {
    this.code = code;
  }

  public List<Tone> toTones(DodecatonicScale chromaticScale) {
    List<Tone> list = new LinkedList<>();
    ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[8]);
    byteBuffer.putLong(code);
    byteBuffer.position(0);
    int pitch = byteBuffer.get();
    list.add(chromaticScale.getTone(pitch));
    for (int count = 1; count < 8; ++count) {
      int myByte = byteBuffer.get() & 0xff;
      if (myByte == 0)
        break;
      pitch += myByte - offset;
      list.add(chromaticScale.getTone(pitch));
    }
    return list;
  }

  private static final long[] mask = new long[] { //
      0x0000000000000000L, //
      0xff00000000000000L, //
      0xffff000000000000L, //
      0xffffff0000000000L, //
      0xffffffff00000000L, //
      0xffffffffff000000L, //
      0xffffffffffff0000L, //
      0xffffffffffffff00L, //
      0xffffffffffffffffL, //
  };

  /** @param size
   * @return TrackingCurve as this instance, but only with notes [0, 1, ..., size - 1] */
  public TrackingCurve subCurve(int size) {
    return new TrackingCurve(code & mask[size]);
  }

  public TrackingCurve normalizeCurve(KeySignature keySignature) {
    return transpose(-keySignature.tonic());
  }

  public TrackingCurve transpose(int delta) {
    ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[8]);
    byteBuffer.putLong(code);
    byteBuffer.put(0, (byte) Math.floorMod(byteBuffer.get(0) + delta, 12));
    return new TrackingCurve(byteBuffer.getLong(0));
  }

  @Override
  public String toString() {
    return String.format("%016x", code);
  }

  @Override
  public boolean equals(Object object) {
    TrackingCurve trackingCurve = (TrackingCurve) object;
    return code == trackingCurve.code;
  }

  @Override
  public int hashCode() {
    int code_lo = (int) (code);
    int code_hi = (int) (code >> 32);
    return code_lo | code_hi;
  }

  @Override
  public int compareTo(TrackingCurve trackingCurve) {
    return Long.compare(code, trackingCurve.code);
  }
}

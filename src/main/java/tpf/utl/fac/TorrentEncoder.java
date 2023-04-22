// code by jph
package tpf.utl.fac;

import tpf.eng.Natur;
import tpf.eng.Note;
import tpf.eng.Tone;
import tpf.gui.TicksRange;
import tpf.syn.Torrent;

public class TorrentEncoder {
  /** @param myTorrent
   * @param swap45
   * @param duration
   * @return */
  public static String encodeIvoryDelta(Torrent myTorrent, boolean swap45, final boolean duration) {
    char[] myChar = new char[myTorrent.list.size() - 1]; // last byte is always zero
    int count = -1;
    Note myPrev = null;
    int encode = 0; // char 0 is not the most elegant if duration==false, but acceptable
    for (Note myNote : myTorrent) {
      if (0 <= count) {
        int jump = swap45 ? IvoryDeltaEncoder.encodeJump(myPrev, myNote) : IvoryDeltaEncoder.encodeJumpExact(myPrev, myNote); // encode pitch
        myChar[count] = (char) (encode + jump);
      }
      myPrev = myNote;
      // the bit shift by 5 means * 32 where 32 is larger than Flow.values().length
      if (duration)
        encode = myNote.getTicks() << 5; // encode ticks, zero length as '0' should never happen
      ++count;
    }
    return new String(myChar);
  }

  public static String encodeNatur_PitchDelta(final int tonic, Torrent myTorrent) {
    char[] myChar = new char[myTorrent.list.size() - 1]; // last byte is always zero
    int count = -1;
    Note myPrev = null;
    for (Note myNote : myTorrent) {
      if (0 <= count) {
        int natur = Natur.mod12(myPrev.getTone().pitch - tonic);
        int jump = Math.min(Math.max(-24, myPrev.getTone().pitch - myNote.getTone().pitch), 24); // encode pitch
        myChar[count] = (char) (natur + ((24 + jump) << 4));
      }
      myPrev = myNote;
      ++count;
    }
    return new String(myChar);
  }

  public static String encodeToneMod12(Torrent myTorrent) {
    char[] myChar = new char[myTorrent.list.size()]; // last byte is always zero
    int count = 0;
    for (Note myNote : myTorrent) {
      Tone myTone = myNote.getTone().getMod12();
      int hash = 8 + myTone.ivory().ivory() * 5 + myTone.alter;
      if (hash <= 0)
        throw new RuntimeException("change hash formula");
      myChar[count] = (char) hash;
      ++count;
    }
    return new String(myChar);
  }

  public static TicksRange locate(int ticks, Torrent myTorrent, int index, int length) {
    return new TicksRange( //
        ticks + myTorrent.ticksBeforeNote(index), //
        ticks + myTorrent.ticksBeforeNote(index + length));
  }
  //
  // public static String encodeExact(Torrent myTorrent) {
  // char[] myChar = new char[myTorrent.myList.size() - 1]; // last byte is always zero
  // int count = -1;
  // Note myPrev = null;
  // int encode = 0;
  // for (Note myNote : myTorrent) {
  // if (0 <= count) {
  // int jump = IvoryEncoder.encodeJumpExact(myPrev, myNote); // encode pitch
  // myChar[count] = (char) (encode + jump);
  // }
  // myPrev = myNote;
  // // the bit shift by 5 means * 32 where 32 is larger than Flow.values().length
  // encode = myNote.ticks << 5; // encode ticks, zero length as '0' should never happen
  // ++count;
  // }
  // return new String(myChar);
  // }
}

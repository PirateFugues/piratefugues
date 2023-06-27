// code by jph
package tpf.enc.utl;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableSet;

import eng.Attributes;
import eng.Note;
import eng.Torrent;
import eng.Voice;
import eng.xml.XmlBeam;
import eng.xml.XmlNote;
import sys.col.HuePalette;
import sys.mat.IntRange;

/** XML decomposition requires rest notes & ties, i.e. different from MultiVoiceRow */
public class MeasureChop {
  final XmlDurationMap noteDurations;
  final XmlDurationMap restDurations;
  public final int measure;

  public MeasureChop(XmlDurationMap noteDurations, XmlDurationMap restDurations) {
    this.noteDurations = noteDurations;
    this.restDurations = restDurations;
    measure = noteDurations.division.measure;
    if (measure != restDurations.division.measure)
      throw new RuntimeException("maps are incompatible");
  }

  public List<List<XmlNote>> fromVoice(Voice myVoice, final int entry, int total) {
    int ticks = entry;
    List<XmlNote> myList = new LinkedList<>();
    for (Entry<Integer, Torrent> myEntry : myVoice) {
      int delta = myEntry.getKey() - ticks;
      if (0 < delta) {
        myList.addAll(restDurations.getRestList(ticks, delta));
        ticks += delta;
      }
      Torrent torrent = myEntry.getValue();
      Attributes myAttributes = torrent.attributes;
      Color color = myAttributes.isAppended() ? HuePalette.LUMA.getColor(myAttributes.getIndex()) : Color.gray; // darker()
      for (Note note : myEntry.getValue()) {
        myList.addAll(noteDurations.getList(ticks, note, color));
        ticks += note.ticks();
      }
    }
    int delta = total - ticks;
    if (0 < delta) {
      myList.addAll(restDurations.getRestList(ticks, delta));
      ticks += delta; // obsolete
    }
    return chop(myList, entry);
  }

  public List<List<XmlNote>> fromIntercepts(NavigableSet<Integer> myNavigableSet, final int entry, int total) {
    List<XmlNote> myList = new ArrayList<>();
    int count = entry;
    for (int ticks : myNavigableSet) {
      int delta = ticks - count;
      if (0 < delta) {
        myList.addAll(restDurations.getRestList(count, delta));
        count += delta;
      }
    }
    int delta = total - count;
    if (0 < delta) {
      myList.addAll(restDurations.getRestList(count, delta));
      count += delta; // obsolete
    }
    return chop(myList, entry);
  }

  private List<List<XmlNote>> chop(List<XmlNote> myLongList, int entry) {
    List<List<XmlNote>> myCollection = new ArrayList<>();
    List<XmlNote> myList = new ArrayList<>();
    for (XmlNote myXmlNote : myLongList) {
      myList.add(myXmlNote);
      entry += myXmlNote.duration;
      if (entry % measure == 0) {
        myCollection.add(compileBeams(myList));
        myList = new ArrayList<>();
      }
    }
    if (!myList.isEmpty())
      myCollection.add(compileBeams(myList));
    return myCollection;
  }

  /** beam computation for import in Finale
   * 
   * @param myList
   * @return */
  private static List<XmlNote> compileBeams(List<XmlNote> myList) {
    for (int c0 : IntRange.positive(myList.size() - 1)) {
      XmlNote myOne = myList.get(c0);
      if (!myOne.isRest()) {
        XmlNote myTwo = myList.get(c0 + 1);
        if (!myTwo.isRest() && myOne.type.equals(myTwo.type) && myOne.duration == myTwo.duration) {
          myOne.xmlBeam = myOne.xmlBeam == null ? XmlBeam._begin : XmlBeam._continue;
          myTwo.xmlBeam = XmlBeam._end;
        }
      }
    }
    return myList;
  }
}

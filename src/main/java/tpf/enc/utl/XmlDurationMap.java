// code by jph
package tpf.enc.utl;

import java.awt.Color;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.TreeMap;

import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.Scalar;
import eng.Division;
import eng.Note;
import eng.Tone;
import eng.xml.XmlMeta;
import eng.xml.XmlNote;
import eng.xml.XmlType;
import sys.mat.IntRange;
import sys.mat.Ratio;

public class XmlDurationMap {
  public final Division division;
  final int[] grad;
  Map<Integer, NavigableMap<Integer, XmlNote>> map = new HashMap<>();

  public XmlDurationMap(Division division, final int quarter, final int maxdots) {
    this.division = division;
    int measure = division.measure;
    grad = new int[measure];
    for (int ticks : IntRange.positive(measure)) {
      grad[ticks] = division.depthAt(ticks);
      map.put(ticks, new TreeMap<>());
    }
    for (XmlType myXmlType : XmlType.values()) {
      for (int dots : IntRange.positive(maxdots + 1)) {
        Scalar myMultiplier = XmlNote.multiplier.get(dots);
        if (myXmlType.isAvailable(quarter, myMultiplier)) {
          int duration = myXmlType.duration(quarter, myMultiplier);
          for (int ticks : IntRange.positive(measure))
            if (canInsert(ticks, duration, 1)) {
              XmlNote xmlNote = new XmlNote();
              xmlNote.duration = duration;
              xmlNote.type = myXmlType;
              xmlNote.dots = dots;
              map.get(ticks).put(duration, xmlNote);
            }
        }
      }
      {
        Scalar multiplier = RationalScalar.of(2, 3); // triole
        if (myXmlType.isAvailable(quarter, multiplier)) {
          int duration = myXmlType.duration(quarter, multiplier);
          for (int ticks : IntRange.positive(measure))
            if (canInsert(ticks, duration, 1)) {
              XmlNote myXmlNote = new XmlNote();
              myXmlNote.duration = duration;
              myXmlNote.type = myXmlType;
              myXmlNote.ratio = Ratio.of(multiplier);
              map.get(ticks).put(duration, myXmlNote);
            }
        }
      }
    }
    for (int ticks : IntRange.positive(measure))
      if (!map.containsKey(ticks))
        throw new RuntimeException("missing entries at ticks " + ticks);
  }

  private boolean canInsert(int ticks, int duration, int tolerance) {
    int cmp = grad[ticks];
    int measure = division.measure;
    boolean myBoolean = true;
    for (int ofs : IntRange.positive(duration)) {
      int val = grad[Math.floorMod(ticks + ofs, measure)];
      myBoolean &= cmp <= val + tolerance;
      myBoolean &= ticks + ofs < measure;
    }
    return myBoolean;
  }

  public List<XmlNote> getList(int ticks, Note note, Color color) {
    List<XmlNote> list = new LinkedList<>();
    int duration = note.ticks();
    XmlNote xmlNote = null;
    while (0 != duration) {
      Entry<Integer, XmlNote> entry = map.get(division.modMeasure(ticks)).lowerEntry(duration + 1);
      if (entry == null) {
        System.out.println("division " + division);
        System.out.println("ticks    " + ticks);
        System.out.println("duration " + duration);
        duration = 0;
        break;
      }
      // ---
      xmlNote = new XmlNote();
      xmlNote.step = XmlMeta.stepOf(note.tone().diatoneAlter());
      xmlNote.alter = note.tone().diatoneAlter().alter();
      xmlNote.octave = note.tone().ivory().octave() - Tone.CENTER_OCTAVE + XmlNote.MIDDLE_OCTAVE;
      xmlNote.duration = entry.getValue().duration;
      xmlNote.tie = true;
      xmlNote.voice = 1;
      xmlNote.type = entry.getValue().type;
      xmlNote.dots = entry.getValue().dots;
      xmlNote.ratio = entry.getValue().ratio; // myFraction.num;
      xmlNote.color = color;
      list.add(xmlNote);
      // ---
      ticks += entry.getKey();
      duration -= entry.getKey();
    }
    if (Objects.nonNull(xmlNote))
      xmlNote.tie = false;
    return list;
  }

  public List<XmlNote> getRestList(int ticks, int duration) {
    List<XmlNote> list = new LinkedList<>();
    while (0 != duration) {
      Entry<Integer, XmlNote> entry = map.get(division.modMeasure(ticks)).lowerEntry(duration + 1);
      // ---
      XmlNote xmlNote = new XmlNote();
      xmlNote.step = null; // to indicate that rest
      xmlNote.duration = entry.getValue().duration;
      xmlNote.voice = 1;
      xmlNote.type = entry.getValue().type;
      xmlNote.dots = entry.getValue().dots;
      xmlNote.ratio = entry.getValue().ratio; // myFraction.num;
      list.add(xmlNote);
      // ---
      ticks += entry.getKey();
      duration -= entry.getKey();
    }
    return list;
  }

  public NavigableMap<Integer, XmlNote> getPartials() {
    NavigableMap<Integer, XmlNote> navigableMap = new TreeMap<>();
    for (Entry<Integer, XmlNote> entry : map.get(0).entrySet())
      if (!entry.getValue().hasTimeModification())
        navigableMap.put(entry.getKey(), entry.getValue());
    return navigableMap;
  }

  public void printout() {
    for (Entry<Integer, NavigableMap<Integer, XmlNote>> entry : new TreeMap<>(map).entrySet())
      System.out.println(String.format("%03d @=%d -> %s", entry.getKey(), grad[entry.getKey()], entry.getValue().keySet().toString()));
  }
}

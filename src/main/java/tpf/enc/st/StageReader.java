// code by jph
package tpf.enc.st;

import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

import eng.Divisions;
import eng.KeySignature;
import eng.scr.Score;
import eng.utl.Stylist;
import eng.utl.TimescalePacker;
import eng.utl.Timeshift;
import sys.dat.UniqueValue;
import sys.mat.IntegerMath;
import tpf.enc.AbstractFormat;
import tpf.enc.DiatonicPrecision;
import tpf.enc.KeyModeDatabaseRequest;
import tpf.enc.TempoDatabaseRequest;
import tpf.utl.ext.Analysis;

/** provides common functionality for {@link Stage1Reader} and {@link Stage2Reader} */
public abstract class StageReader extends AbstractFormat implements KeyModeDatabaseRequest, TempoDatabaseRequest, DiatonicPrecision {
  protected abstract StageHeader getHeader(File myFile) throws Exception;

  protected abstract void getContent(Score score, SortedMap<File, StageHeader> sortedMap) throws Exception;

  @Override
  protected final Score get(File directory) throws Exception {
    Score score = new Score();
    score.isKeyModeValid = false;
    SortedSet<Integer> setType = new TreeSet<>();
    Set<Integer> setMeasure = new HashSet<>();
    Set<Integer> setQuarter = new HashSet<>();
    UniqueValue<String> uniqueMeter = UniqueValue.empty();
    SortedMap<File, StageHeader> headers = new TreeMap<>();
    // ---
    for (File myFile : new TreeSet<>(Arrays.asList(directory.listFiles((myFile, myString) -> myString.matches("\\d\\d"))))) {
      StageHeader stageHeader = getHeader(myFile);
      score.comment = stageHeader.comment;
      setType.addAll(stageHeader.type);
      setQuarter.add(stageHeader.quarter.orElseThrow());
      uniqueMeter.set(stageHeader.meter.orElseThrow());
      setMeasure.add(stageHeader.getMeasure());
      headers.put(myFile, stageHeader);
    }
    if (setType.size() != 1)
      System.out.println(directory.getName() + " tonics " + setType);
    score.keySignature = KeySignature.fromType(setType.first());
    int measure = IntegerMath.lcm(setMeasure); // this ... is ... Stanford!
    score.quarter = IntegerMath.lcm(setQuarter);
    score.division = Divisions.best(score.quarter, measure, uniqueMeter.orElseThrow());
    // ---
    getContent(score, headers);
    new TimescalePacker(score, true).pack();
    Timeshift.advanceEntry(score);
    Stylist.defaultStyle(score);
    Stylist.reasonableMeter(score);
    Analysis.assertEntryOnTicks(score);
    return score;
  }
}

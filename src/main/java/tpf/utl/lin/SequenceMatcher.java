// code by jph
package tpf.utl.lin;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import eng.ScoreArray;
import eng.ScoreEntry;
import sys.mat.IntRange;
import tpf.Manager;
import tpf.dat.Canon;
import tpf.dat.Tag;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreArrays;
import tpf.eng.mus.ScoreOps;
import tpf.gui.TicksRange;
import tpf.plg.Plugin;
import tpf.prj.mat.ItemMatcher;
import tpf.prj.mat.MatchItem;

public class SequenceMatcher extends ItemMatcher {
  final List<Integer> deltaIvoryList;
  final int[] div;

  public SequenceMatcher(int deltaIvory, int[] depth) {
    deltaIvoryList = Arrays.asList(deltaIvory);
    this.div = depth;
  }

  @Override
  protected void protected_visit(Tag myTag, Score myScore) {
    // PerformanceNode.insert("start");
    for (int depth : div) {
      final int width = myScore.division.valueAtSafe(depth);
      IvoryProgression myIvoryProgression = new IvoryProgression();
      myIvoryProgression.setDeltaIvoryList(deltaIvoryList);
      myIvoryProgression.setDeltaTicksList(myScore.division.getList().subList(depth, depth + 1));
      myIvoryProgression.update(myScore);
      // ---
      Bridges myBridges = myIvoryProgression.myBridgesList.get(0);
      // ---
      NavigableSet<Integer> myMarks = new TreeSet<>();
      NavigableMap<ScoreEntry, Integer> myNavigableMap = new TreeMap<>();
      ScoreOps.getNoteEntries(myScore).keySet().forEach(myScoreEntry -> myNavigableMap.put(myScoreEntry, 0));
      for (Entry<Integer, List<Bridge>> myEntry : myBridges.navigableMap.entrySet()) {
        for (Bridge myBridge : myEntry.getValue()) {
          int ticks = myBridge.ticks;
          int remain = myBridge.list.size();
          for (int voice : myBridge.list) {
            ScoreEntry myScoreEntry = new ScoreEntry(ticks, voice);
            myNavigableMap.put(myScoreEntry, remain);
            myMarks.add(ticks); // not sure if it's necessary here, or outside fine
            ticks += width;
            --remain;
          }
        }
      }
      // ---
      int ticks = -1;
      ScoreArray myScoreArray = ScoreArrays.create(myScore);
      while (myMarks.higher(ticks) != null) {
        ticks = myMarks.higher(ticks);
        List<Integer> myList = myNavigableMap.subMap(ScoreEntry.ticksMark(ticks), ScoreEntry.ticksMark(ticks + width)) //
            .values().stream().sorted().collect(Collectors.toList());
        int median = myList.get(myList.size() * 1 / 3);
        // ---
        if (1 < median) {
          final int length = median * width;
          boolean myBoolean = false;
          for (int voice : new IntRange(myScore.voices())) {
            String myString = myScoreArray.booleanString(voice, ticks, 2 * width);
            myBoolean |= myString.charAt(0) == 'h' && myString.startsWith(myString.substring(width));
          }
          if (myBoolean) {
            if (!reportMatch(ScoreEntry.ticksMark(ticks), depth + "." + median, new TicksRange(ticks, ticks + length)))
              return;
            ticks += length - 1; // higher will be evoked, maybe next is at ticks + length
          }
        }
      }
    }
    // PerformanceNode.insert("end");
  }

  @Override
  public Plugin style(ScoreModel scoreModel, MatchItem matchItem) {
    scoreModel.ivoryProgression.setDeltaIvoryList(deltaIvoryList);
    List<Integer> myList = new LinkedList<>();
    for (int depth : div)
      myList.add(scoreModel.myScore.division.valueAtSafe(depth));
    scoreModel.ivoryProgression.setDeltaTicksList(myList);
    return Plugin.Tower;
  }

  @Override
  protected String protected_getTitle() {
    List<Integer> list = new LinkedList<>();
    for (int depth : div)
      list.add(depth);
    return String.format("ivory jump %d, interval ", deltaIvoryList.get(0)) + list;
  }

  public static void quickDemo() {
    Canon canon = new Canon("BenchmarkBach");
    System.out.println(canon.musedataSet);
    ScoreModel scoreModel = new ScoreModel(new Manager(), new Score(), Collections.emptySet());
    scoreModel.musedataSet.addAll(canon.musedataSet);
    scoreModel.searchThread(new SequenceMatcher(-1, new int[] { 0 }));
  }

  public static void main(String[] args) {
    quickDemo();
  }
}

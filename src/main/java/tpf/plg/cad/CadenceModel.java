// code by jph
package tpf.plg.cad;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import ch.alpine.sonata.tri.Triad;
import ch.alpine.sonata.tri.TriadFormat;
import ch.alpine.sonata.tri.TriadText;
import sys.dat.Manager;
import sys.dat.MapComparator;
import tpf.dat.cad.CadenceResultSet;
import tpf.dat.cad.CadenceSheaf;
import tpf.eng.mod.ScoreModel;

public class CadenceModel {
  final ScoreModel scoreModel;
  public TriadText triadText = TriadText.HARMONIC;
  public boolean extendedSuggestions = false;
  public int maxLength = CadenceSheaf.maxlength;
  // ---
  public List<CadenceRow> vector = new ArrayList<>();
  Triad myBeg = null;
  Triad myEnd = null;
  private List<Triad> labelList = Collections.emptyList();
  public final ChordSelector chordSelector = new ChordSelector();

  public CadenceModel(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    // ---
    Manager manager = scoreModel.manager;
    final String myKey = "CadenceModel.";
    try {
      triadText = TriadText.valueOf(manager.getString(myKey + "chordText", "" + triadText).toUpperCase());
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    extendedSuggestions = manager.getBoolean(myKey + "extendedSuggestions", extendedSuggestions);
    maxLength = manager.getInteger(myKey + "maxLength", maxLength);
  }

  public TriadFormat getTriadFormat() {
    return triadText.getTriadFormat(scoreModel.myScore.keySignature, scoreModel.myScore.keyMode());
  }

  public void buildMap() {
    try {
      labelList = scoreModel.getCadenceSheaf().labelList().stream().map(triad -> fromKeySign0(triad)).collect(Collectors.toList());
      // ---
      chordSelector.setSelection(labelList);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  public void setBegEnd(Triad myLo, Triad myHi) {
    myBeg = myLo;
    myEnd = myHi;
    updateAll();
  }

  public void toggleBeg(Triad triad) {
    // myBeg = myTriad.equals(myBeg) ? null : myTriad;
    setBegEnd(triad.equals(myBeg) ? null : triad, myEnd);
  }

  public void toggleEnd(Triad triad) {
    // myEnd = myTriad.equals(myEnd) ? null : myTriad;
    setBegEnd(myBeg, triad.equals(myEnd) ? null : triad);
  }

  public boolean hasBegOrEndFilter() {
    return myBeg != null || myEnd != null;
  }

  public Triad toKeySign0(Triad triad) {
    int delta = scoreModel.myScore.keySignature.tonic();
    return triad.transposed(-delta);
  }

  private Triad fromKeySign0(Triad triad) {
    int delta = scoreModel.myScore.keySignature.tonic();
    return triad.transposed(delta);
  }

  public void updateAll() {
    boolean _myBeg = myBeg != null;
    boolean _myEnd = myEnd != null;
    if (!_myBeg && _myEnd)
      updateCadence(scoreModel.getCadenceSheaf().stepTo(toKeySign0(myEnd)), this::fromKeySign0);
    else if (_myBeg && !_myEnd)
      updateCadence(scoreModel.getCadenceSheaf().stepFrom(toKeySign0(myBeg)), this::fromKeySign0);
    else if (_myBeg && _myEnd)
      updateCadence(scoreModel.getCadenceSheaf().fromTo(toKeySign0(myBeg), toKeySign0(myEnd), maxLength), this::fromKeySign0);
    else
      // TODO TPF user defined cadence list; copy paste chords for cadenceCustom list
      updateCadence(new CadenceResultSet(), this::fromKeySign0);
    repaintRows();
  }

  public void updateSet(CadenceResultSet cadenceResultSet) {
    chordSelector.setSelection(labelList);
    updateCadence(cadenceResultSet, Function.identity());
    repaintRows();
  }

  public void repaintRows() {
    for (CadenceRow cadenceRow : vector)
      cadenceRow.repaint();
  }

  private void updateCadence(CadenceResultSet cadenceResultSet, Function<Triad, Triad> function) {
    int index = 0;
    for (List<Triad> list : cadenceResultSet.getLists()) {
      vector.get(index).setCadence(list.stream().map(triad -> function.apply(triad)).collect(Collectors.toList()), cadenceResultSet.get(list));
      ++index;
      if (vector.size() <= index)
        break;
    }
    for (; index < vector.size(); ++index)
      vector.get(index).setCadence(List.of(new Triad[] {}), 0);
  }

  public void toggleSelected(Triad triad) {
    chordSelector.toggleSelected(triad, labelList); // myScoreModel.getCadenceSheaf().labelList()
    repaintRows();
  }

  public Triad getSelectedTriad() {
    return chordSelector.getSelectedTriad();
  }

  public void incrementSelection(int delta) {
    chordSelector.incrementSelection(delta);
    repaintRows();
  }

  /** selection sorted from top to bottom, chords are unique
   * 
   * @param set */
  public void setSelectionUnsorted(Set<Triad> set) {
    Map<Triad, Integer> map = new HashMap<>();
    int count = 0;
    for (Triad triad : labelList)
      map.put(triad, ++count);
    List<Triad> list = new ArrayList<>(set);
    Collections.sort(list, MapComparator.integer(map));
    setSelection(list);
  }

  /** invoked when {@link CadenceRow} is left-clicked
   * 
   * @param list */
  public void setSelection(List<Triad> list) {
    chordSelector.setSelection(list);
    scoreModel.towerModel.setCadenceFilter(list);
    repaintRows();
  }

  public void clearSelection() {
    chordSelector.setSelection(labelList);
    scoreModel.towerModel.setCadenceFilter(null);
    repaintRows();
  }

  public void cadenceFromString(String myString) {
    // TODO TPF reactivate
    // List<String> myList = new LinkedList<>();
    // StringTokenizer myStringTokenizer = new StringTokenizer(myString);
    // while (myStringTokenizer.hasMoreTokens()) {
    // String myToken = myStringTokenizer.nextToken();
    // // boolean myBoolean = true;
    // // for (char myChar : myToken.toCharArray())
    // // myBoolean &= myChar < 0x3000;
    // // if (myBoolean)
    // myList.add(myToken);
    // }
    // if (myList.isEmpty()) {
    // System.out.println("clipboard contains " + myString);
    // } else {
    // myList = myList.subList(0, Math.min(myList.size(), CadenceSheaf.default_maxlength));
    // Collection<TriadFormat> myCollection = Arrays.asList(new TriadFormat[] { //
    // // ---
    // getSheafFormat(), //
    // new ChromaticFormat(myScoreModel.myScore.myKeySignature, new ChromaticAscii()), //
    // new ChromaticFormat(myScoreModel.myScore.myKeySignature, new ChromaticUnicode()), //
    // IntrinsicFormat.absolute, //
    // });
    // for (TriadFormat myTriadFormat : myCollection)
    // if (myTriadFormat.hasAllTriads(myList)) {
    // myBeg = null;
    // myEnd = null;
    // ChordTranslator myChordTranslator = new ChordTranslator(myTriadFormat, getSheafFormat());
    // updateAll();
    // myVector.get(0).setCadence(myChordTranslator.translateAll(myList), 0); // append
    // myVector.get(0).repaint();
    // break;
    // }
    // }
  }

  public void updateCadenceLabels(CadenceSheaf cadenceSheaf) {
    int index = 0;
    for (Triad triad : labelList) {
      vector.get(index).setChordId(triad);
      ++index;
      if (vector.size() <= index)
        break;
    }
  }

  public void manifest(Manager manager) {
    final String myKey = "CadenceModel.";
    manager.setProperty(myKey + "chordText", "" + triadText);
    manager.setProperty(myKey + "extendedSuggestions", "" + extendedSuggestions);
    manager.setProperty(myKey + "maxLength", "" + maxLength);
  }
}

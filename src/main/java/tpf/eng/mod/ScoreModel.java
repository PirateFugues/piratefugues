// code by jph
package tpf.eng.mod;

import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedSet;
import java.util.Timer;
import java.util.TreeSet;
import java.util.stream.Collectors;

import javax.swing.JOptionPane;

import eng.DodecatonicScale;
import eng.Dynamics;
import eng.Harmony;
import eng.KeyMode;
import eng.KeySignature;
import eng.Natur;
import eng.Note;
import eng.Ornament;
import eng.Scale;
import eng.ScaleTranspose;
import eng.ScoreArray;
import eng.Voice;
import eng.enc.utl.CoverageBundle;
import eng.enc.utl.ScoreChords;
import eng.hrm.Theory;
import eng.hrm.TheoryType;
import eng.jnt.ScoreArrays;
import eng.prj.bol.Projection;
import eng.prj.bol.ProjectionAttributes;
import eng.prj.bol.ScoreImages;
import eng.scr.Repertoire;
import eng.scr.Score;
import eng.tri.Triad;
import eng.utl.ScoreMerge;
import eng.utl.Timeshift;
import snd.smp.Metronome;
import sys.mat.IntRange;
import tmp.Manager;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.MusedataVisitor;
import tpf.dat.Musedatas;
import tpf.dat.cad.CadenceSheaf;
import tpf.dat.cad.CadenceStatic;
import tpf.eng.sub.CloseSubscriber;
import tpf.eng.sub.ConditionerSubscriber;
import tpf.eng.sub.EditorSubscriber;
import tpf.eng.sub.InlaySubscriber;
import tpf.eng.sub.MeasureSubscriber;
import tpf.eng.sub.MetaSubscriber;
import tpf.eng.sub.SubscriberList;
import tpf.eng.sub.TextSubscriber;
import tpf.gui.MeasureCounter;
import tpf.gui.win.FrameGroup;
import tpf.plg.Plugin;
import tpf.plg.cad.CadenceModel;
import tpf.plg.edt.FlattenPolicy;
import tpf.plg.edt.NoteEditor;
import tpf.plg.key.KeyboardModel;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.ConditionerBuild;
import tpf.prj.cmp.Rating;
import tpf.prj.mat.ItemMatcher;
import tpf.prj.mat.MatchDialog;
import tpf.syn.bld.FugalBuilder;
import tpf.syn.bld.InlayBuilder;
import tpf.syn.bld.InlayBuilderSubscriber;
import tpf.syn.bld.PianoBuilder;
import tpf.syn.bld.TowerBuilder;
import tpf.syn.sel.SelectorModel;
import tpf.syn.tan.TangentsScore;
import tpf.syn.var.DiatonicVariations;
import tpf.syn.var.Variation;
import tpf.utl.fac.TorrentMatchers;
import tpf.utl.lin.IvoryProgression;

/** manages display and modification to a {@link Score} */
public class ScoreModel {
  public final Score myScore;
  public Snapshot snapshot;
  public Repertoire repertoire;
  public final Manager manager;
  /** chromatic transpose for playback, bounds, ... */
  public int transpose = 0;
  public int ivoryMargin = 0;
  public final DisplayConfiguration displayConfiguration;
  public transient int selectedVoiceIndex = 0;
  public ScoreChords scoreChordsAmbience;
  public ScoreChords scoreChordsInstance;
  public Map<Integer, Triad> chordProjectMap; // = new HashMap<>();
  // public HeptaCoverage heptaCoverage;
  public FlattenPolicy flattenPolicy = FlattenPolicy.factor;
  /** not ideal since redundant, better to do computations using score.period */
  public TangentsScore tangentsScore = null;
  public TangentsScore tangentsScorePlain = null;
  public final IvoryProgression ivoryProgression = new IvoryProgression();
  /** never null */
  Ornament ornament_selected = Ornament.Prall;
  /** never null */
  Dynamics dynamics_selected = Dynamics.mf;
  // ---
  public Set<Rating> ratingBlock = EnumSet.noneOf(Rating.class);
  // ---
  public List<VoiceModel> voiceModelList = new ArrayList<>();
  public KeyboardModel keyboardModel = new KeyboardModel();
  public final CadenceModel cadenceModel;
  // public final HeptaModel heptaModel;
  public PlaybackModel playbackModel = new PlaybackModel() {
    @Override
    public int getTranspose() {
      return transpose;
    }
  };
  public ClefBoundsModel clefBoundsModel = new ClefBoundsModel() {
    @Override
    public int getTranspose() {
      return transpose;
    }

    @Override
    public KeySignature getKeySignature() {
      return myScore.keySignature;
    }
  };
  public final FrameGroup frameGroup = new FrameGroup();
  // ---
  public final Map<Condition, Projection> conditionMap = new EnumMap<>(Condition.class);
  // ---
  public final TowerModel towerModel;
  public final TowerBuilder towerBuilder;
  public final FugalBuilder fugalBuilder;
  public final PianoBuilder pianoBuilder;
  public final InlayBuilder inlayBuilder;
  /** for inlay thread and condition set QUESTION: is this for any recurring task !? */
  public Timer timer = new Timer();
  public Metronome metronome = new Metronome();
  // ---
  public final SortedSet<Musedata> musedataSet = new TreeSet<>(); // sorted for canon gui, ...
  public final Set<Harmony> harmonySet = EnumSet.noneOf(Harmony.class);
  public final Set<KeyMode> keyModeSet = EnumSet.noneOf(KeyMode.class);
  public TorrentMatchers torrentMatchers = TorrentMatchers.ivory;
  // ---
  public boolean matcherEnabled = false;
  public boolean matcherUnique = true; // TODO TPF this should go to SearchModel
  public static final List<Integer> matcherLimits = Arrays.asList(200, 500, 1000, 2000);
  public int matcherLimit = 500;
  // ---
  public boolean conditionerTangentsBundle = true; // TODO TPF move somewhere else
  // ---
  public final SubscriberList<MetaSubscriber> metaSubscribers = new SubscriberList<>();
  public final SubscriberList<EditorSubscriber> editorSubscribers = new SubscriberList<>();
  public final SubscriberList<InlaySubscriber> inlaySubscribers = new SubscriberList<>();
  public final SubscriberList<InlayBuilderSubscriber> inlayBuilderSubscribers = new SubscriberList<>();
  public final SubscriberList<MeasureSubscriber> measureSubscribers = new SubscriberList<>();
  public final SubscriberList<TextSubscriber> textSubscribers = new SubscriberList<>();
  public final SubscriberList<CloseSubscriber> closeSubscribers = new SubscriberList<>();
  public final SubscriberList<ConditionerSubscriber> conditionerSubscribers = new SubscriberList<>();
  // public final SubscriberList<MacroSubscriber> myMacroSubscribers = new SubscriberList<>();
  public final List<MusedataVisitor> musedataVisitors = new LinkedList<>();
  public final TensionModel tensionModel;
  // ---
  public final PlaybackScheduler playbackScheduler;
  public final AudioModel audioModel;
  public final SelectorModel selectorModel = new SelectorModel();
  // public final MeasureSpice myMeasureSpice;
  // ---
  /** determines if view is updated during playback */
  public volatile boolean auto_scroll;
  public TheoryType theoryType = TheoryType.uniform;
  // ---
  /** total time for editing */
  public DurationTracker durationTracker = new DurationTracker(5000);
  public final ProjectionAttributes projectionAttributes = new ProjectionAttributes();

  public ScoreModel(final Manager manager, Score score, Set<Condition> set) {
    this.myScore = score;
    this.manager = manager;
    transpose = manager.getInteger("Transpose", transpose);
    musedataSet.addAll(Musedatas.valuesOf(manager.getListString("Musedata.Set", "", ",")));
    // ---
    clefBoundsModel.init(manager);
    displayConfiguration = new DisplayConfiguration(manager);
    cadenceModel = new CadenceModel(this);
    // heptaModel = new HeptaModel(score) {
    // @Override
    // public void heptaChanged() {
    // requestTickedRepaint();
    // }
    // };
    // ---
    // redundant: also in implied() !
    snapshot = new Snapshot(ScoreArrays.create(score.voices, ticksWithBlank()));
    repertoire = score.getRepertoire();
    refreshTangents();
    // ---
    ivoryProgression.setDeltaIvoryList(manager.getListInteger("IvoryProgression", IvoryProgression.empty));
    ivoryProgression.setDeltaTicksList(score.division.getList());
    ivoryProgression.update(score);
    // ---
    projectionAttributes.loadFrom(manager);
    // ---
    if (manager.containsKey("Harmony.Set"))
      for (String myString : manager.getListString("Harmony.Set", "", ","))
        try {
          harmonySet.add(Harmony.valueOf(myString));
        } catch (Exception exception) {
          exception.printStackTrace();
        }
    else {
      harmonySet.add(Harmony.SUB1);
      harmonySet.add(Harmony.DOM0); // minimum
      harmonySet.add(Harmony.DOM1);
    }
    // ---
    if (manager.containsKey("KeyMode.Set"))
      for (String myString : manager.getListString("KeyMode.Set", "", ","))
        try {
          keyModeSet.add(KeyMode.valueOf(myString));
        } catch (Exception exception) {
          exception.printStackTrace();
        }
    else {
      keyModeSet.addAll(EnumSet.of(KeyMode.Ionian, KeyMode.Aeolian));
      if (score.isKeyModeValid)
        keyModeSet.addAll(EnumSet.of(score.keyMode()));
    }
    // ---
    for (String myString : manager.getListString("Rating.Block", "", ","))
      try {
        ratingBlock.add(Rating.valueOf(myString));
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    // ---
    try {
      torrentMatchers = TorrentMatchers.valueOf(manager.getString("TorrentMatchers", torrentMatchers.toString()));
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    {
      matcherEnabled = manager.getBoolean("matcherEnabled", matcherEnabled);
      matcherUnique = manager.getBoolean("matcherUnique", matcherUnique);
      matcherLimit = manager.getInteger("matcherLimit", matcherLimit);
    }
    {
      conditionerTangentsBundle = manager.getBoolean("conditionerTangentsBundle", conditionerTangentsBundle);
    }
    // ---
    for (Voice voice : score.voices)
      voiceModelList.add(new VoiceModel(this, voice));
    // ---
    for (Condition condition : set)
      conditionMap.put(condition, condition.getProjection(projectionAttributes));
    // ---
    towerModel = new TowerModel(this);
    towerBuilder = new TowerBuilder(this);
    fugalBuilder = new FugalBuilder(this);
    pianoBuilder = new PianoBuilder(this);
    inlayBuilder = new InlayBuilder(this);
    // ---
    tensionModel = new TensionModel(this);
    // ---
    playbackScheduler = new PlaybackScheduler(this);
    audioModel = new AudioModel(this);
    // ---
    // myMeasureSpice = new MeasureSpice(this);
    // myTowerBuilder.mySpiceList.add(myMeasureSpice);
    // myPianoBuilder.mySpiceList.add(myMeasureSpice);
    // ---
    cadenceModel.buildMap();
    ScoreChords am = ScoreChords.ambience(getTheory());
    scoreChordsAmbience = ScoreChordsExt.updateCoverage(am, score);
    ScoreChords in = ScoreChords.instance(getTheory());
    scoreChordsInstance = ScoreChordsExt.updateCoverage(in, score);
    {
      CoverageBundle coverageBundle = new CoverageBundle(scoreChordsInstance);
      chordProjectMap = coverageBundle.projectOnsets();
    }
    // ---
    // heptaCoverage = new HeptaCoverage(score);
    // ---
    try {
      if (manager.containsKey("TheoryType"))
        theoryType = TheoryType.valueOf(manager.getString("TheoryType", theoryType.toString()));
    } catch (Exception exception) {
      exception.printStackTrace();
      System.out.println(theoryType);
    }
    durationTracker.millis = manager.getLong("millisEditing", durationTracker.millis);
  }

  public ProjectionAttributes getProjectionAttributesCopy() {
    try {
      return projectionAttributes.getCopy();
    } catch (ClassNotFoundException e) {
      e.printStackTrace();
    } catch (IOException e) {
      e.printStackTrace();
    }
    throw new UnsupportedOperationException();
  }

  public void opening() {
    inlayBuilder.scheduleWith(timer);
  }

  public int measuresWithBlank() {
    return myScore.measures() + displayConfiguration.blank;
  }

  public int ticksWithBlank() {
    return measuresWithBlank() * myScore.measure();
  }

  /** important function
   * 
   * @param ticks_offset
   * @param scoreArrayInsert */
  public void installScoreArray(int ticks_offset, ScoreArray scoreArrayInsert) {
    ScoreArray scoreArray = snapshot.scoreArray.completeClone();
    scoreArray.overwrite(ticks_offset, scoreArrayInsert);
    new ScoreMerge(scoreArray).updateVoices(myScore);
    fireChange(ticks_offset, ticks_offset + scoreArrayInsert.ticks());
  }

  public boolean canEditTorrents() {
    return towerModel.myTowerMap.isEmpty() && !towerBuilder.isComputing && !fugalBuilder.isComputing;
  }

  private void refreshTangents() {
    tangentsScore = new TangentsScore(myScore);
    if (0 < myScore.period) {
      int delta = myScore.division.valueAtSafe(myScore.period);
      for (int shift = delta; shift < myScore.measure(); shift += delta) {
        Score myCopy = myScore.cloneScore();
        // System.out.println(shift + " shift");
        Timeshift.by(myCopy, shift);
        tangentsScore.feedVoices(myCopy.voices);
      }
    }
    // ---
    tangentsScorePlain = new TangentsScore(myScore);
  }

  /** as this performs the main computation, function is called only once from either voicemodel, or scoremodel firechange function
   * 
   * @param beg
   * @param end */
  public void fireChange(final int beg, final int end) {
    if (GlobalSwitch.GLOBAL.debugFeaturesOn) {
      System.out.println(" \\- fireChange " + beg + " " + end);
      // new Exception().printStackTrace();
    }
    durationTracker.markNow();
    final ScoreArray myScoreArray = ScoreArrays.create(myScore.voices, ticksWithBlank());
    if (canEditTorrents()) {
      // FIXME TPF bypass when torrent is dragged in editor etc.
      snapshot = new Snapshot(myScoreArray);
      repertoire = myScore.getRepertoire();
      RepertoireModel myRepertoireModel = new RepertoireModel( //
          repertoire, getDiatonicVariations(false), //
          false
      // inlayBuilder.variationSet.contains(Variation.SWAP45)
      );
      for (VoiceModel myVoiceModel : voiceModelList)
        if (myVoiceModel.inlayMap.isEmpty())
          myRepertoireModel.factor(myVoiceModel.voice); // this flattens
      // TODO TPF need to find if repertoire has structural change => InlayBuilder has to reset!
      refreshTangents();
    }
    ScoreImages scoreImages = new ScoreImages(myScore, myScoreArray, null);
    NavigableSet<Integer> navigableSet = scoreImages.scoreArray.getHits();
    int lo = navigableSet.lower(beg) == null ? 0 : navigableSet.lower(beg);
    int hi = navigableSet.higher(end) == null ? end : navigableSet.higher(end);
    for (Projection projection : conditionMap.values())
      projection.update(scoreImages, lo, hi);
    // if (beg < end) {
    ivoryProgression.update(myScore);
    ScoreChords am = ScoreChords.ambience(getTheory());
    scoreChordsAmbience = ScoreChordsExt.updateCoverage(am, myScore);
    ScoreChords in = ScoreChords.instance(getTheory());
    scoreChordsInstance = ScoreChordsExt.updateCoverage(in, myScore);
    {
      CoverageBundle coverageBundle = new CoverageBundle(scoreChordsInstance);
      chordProjectMap = coverageBundle.projectOnsets();
    }
    // {
    // SequenceMatcher mySequenceMatcher = new SequenceMatcher(-1, new int[] { 0, 1 });
    // mySequenceMatcher.singleScore(this);
    // System.out.println("-1 "+mySequenceMatcher.myVector.size());
    // }
    // {
    // SequenceMatcher mySequenceMatcher = new SequenceMatcher(1, new int[] { 0, 1 });
    // mySequenceMatcher.singleScore(this);
    // System.out.println(" 1 "+mySequenceMatcher.myVector.size());
    // }
    // ---
    // heptaCoverage = new HeptaCoverage(myScore);
    // myHeptaModel.update();
    // ---
    inlayBuilder.queue(new IntRange(lo, hi), snapshot, repertoire); // because called from
                                                                    // voice
    // myMacroSubscribers.forEach(s -> s.fireChange(new IntRange(beg, end)));
    requestTickedRepaint();
  }

  public void fireChangeSingle(Condition condition) {
    if (conditionMap.containsKey(condition)) {
      final int ticks = ticksWithBlank();
      final ScoreArray scoreArray = ScoreArrays.create(myScore.voices, ticks);
      ScoreImages scoreImages = new ScoreImages(myScore, scoreArray, null);
      conditionMap.get(condition).update(scoreImages, 0, ticks);
      requestTickedRepaint();
    }
  }

  public void requestTickedRepaint() {
    frameGroup.requestTickedRepaint();
  }

  // ---
  public void insertBlank(int beg, int end) {
    ScoreArray scoreArray = snapshot.scoreArray.extract(0, beg) //
        .concat(new ScoreArray(snapshot.scoreArray.voices(), end - beg)) //
        .concatSafe(snapshot.scoreArray.extract(beg, snapshot.scoreArray.ticks()));
    myScore.shiftMaps(beg, end);
    new ScoreMerge(scoreArray).updateVoices(myScore);
    fireChange(beg, scoreArray.ticks());
  }

  public void cut(int beg, int end) {
    copy(beg, end);
    // ---
    ScoreArray scoreArray = snapshot.scoreArray.extract(0, beg) //
        .concatSafe(snapshot.scoreArray.extract(end, snapshot.scoreArray.ticks()));
    myScore.shiftMaps(beg, beg - (end - beg)); // reflects end at beg
    new ScoreMerge(scoreArray).updateVoices(myScore);
    fireChange(beg, scoreArray.ticks());
  }

  public void copy(int beg, int end) {
    ScoreClipboard.global.setScoreArray(snapshot.scoreArray.extract(beg, end));
    ScoreClipboard.global.setScoreMaps(myScore, beg, end);
  }

  public void paste(int beg) {
    ScoreArray scoreArray = snapshot.scoreArray.extract(0, beg) //
        .concatSafe(ScoreClipboard.global.getScoreArray()) //
        .concatSafe(snapshot.scoreArray.extract(beg, snapshot.scoreArray.ticks()));
    myScore.shiftMaps(beg, beg + ScoreClipboard.global.getScoreArray().ticks());
    ScoreClipboard.global.getScoreMaps(myScore, beg);
    new ScoreMerge(scoreArray).updateVoices(myScore);
    fireChange(beg, scoreArray.ticks());
  }

  public void pasteChord(int beg) {
    ScoreClipboard.global.chord.getContent(beg, myScore.triad);
    // ScoreClipboard.global.myText.getContent(beg, myScore.text);
    // fireChange(beg, myScoreArray.ticks); // TODO TPF needs care
  }

  private static final void transposeChords(Map<Integer, Triad> dst, Map<Integer, Triad> src, int delta) {
    src.entrySet().stream() //
        .forEach(entry -> dst.put(entry.getKey(), entry.getValue().transposed(delta)));
  }

  public void transpose(int beg, int end, int delta, boolean diatonic) {
    Collection<Note> collection = new LinkedList<>();
    for (Voice voice : myScore.voices)
      collection.addAll(voice.getNoteMapAbsolute().subMap(beg, end).values());
    KeySignature keySignature = myScore.keySignature;
    Scale scale = keySignature.dodecatonicScale();
    // if (diatonic)
    // try {
    // scale = AdaptedDiatonic.create(keySignature.diatonicScale(), collection.stream().map(myNote -> myNote.tone()));
    // } catch (Exception exception) {
    // System.out.println(exception.getMessage());
    // }
    if (collection.stream().map(note -> note.tone().diatoneAlter()).allMatch(scale::containsExact)) {
      ScaleTranspose scaleTranspose = new ScaleTranspose(scale);
      for (Note note : collection)
        scaleTranspose.transposeInstance(note, delta);
      if (scale instanceof DodecatonicScale chromaticScale) {
        transposeChords(myScore.triad, myScore.triad.subMap(beg, end), delta);
      }
      // Factorization.factor(myRepertoire, myScore.myVoices);
      fireChange(beg, end);
    } else {
      System.out.println("scale does not contain all notes");
      System.out.println(scale);
    }
  }

  public CadenceSheaf getCadenceSheaf() {
    return CadenceStatic.getDatabase().of(myScore.keyMode());
  }

  public void setBlank(int blank) {
    displayConfiguration.blank = blank;
    notifyMeasureSubscribers();
    fireChange(0, 0); // ??? need to pass in empty measures
  }

  /** manifest stores additional information */
  public final void manifest() {
    manager.clear();
    frameGroup.manifest();
    manager.setProperty("Transpose", "" + transpose);
    towerBuilder.manifest();
    fugalBuilder.manifest();
    pianoBuilder.manifest();
    inlayBuilder.manifest();
    selectorModel.manifest();
    clefBoundsModel.manifest(manager);
    for (VoiceModel myVoiceModel : voiceModelList)
      myVoiceModel.mainfest();
    manager.setProperty("Rating.Block", ratingBlock.toString());
    playbackScheduler.manifest(manager);
    audioModel.manifest(manager);
    cadenceModel.manifest(manager);
    displayConfiguration.manifest(manager);
    projectionAttributes.manifest(manager);
    // ---
    manager.setProperty("Musedata.Set", musedataSet.toString());
    manager.setProperty("Harmony.Set", harmonySet.toString());
    manager.setProperty("KeyMode.Set", keyModeSet.toString());
    manager.setProperty("IvoryProgression", "" + ivoryProgression.getDeltaIvoryList());
    // for (int voice = 0; voice < myVoiceFlavor.myList.size(); ++voice)
    // myManager.setProperty("VoiceFlavor.Instrumentation." + voice, "" +
    // myVoiceFlavor.myList.get(voice).myInstrumentation);
    manager.setProperty("TheoryType", theoryType.toString());
    manager.setProperty("millisEditing", "" + durationTracker.millis);
    manager.setProperty("TorrentMatchers", "" + torrentMatchers);
    manager.setProperty("matcherEnabled", "" + matcherEnabled);
    manager.setProperty("matcherUnique", "" + matcherUnique);
    manager.setProperty("matcherLimit", matcherLimit);
    manager.setProperty("conditionerTangentsBundle", "" + conditionerTangentsBundle);
    // ---
    protected_manifest();
    manager.manifest();
  }

  /** this is only partially reasonable since mixed models for same score conflict */
  protected void protected_manifest() {
    // empty by default
  }

  /** in order to close model but not to manifest any changes */
  public void destroy() {
    inlayBuilder.cancelTask();
    timer.cancel();
    frameGroup.destroy();
  }

  public final void close() {
    manifest();
    // myKaraokeModel.closeSession();
    destroy();
    closeSubscribers.forEach(CloseSubscriber::close);
  }

  /** invoked when ctrl+w is pressed */
  public void manualClose() {
    // empty by default
  }

  public void notifyMeasureSubscribers() {
    measureSubscribers.forEach(MeasureSubscriber::quarterMeasureOrDivisionChanged);
  }

  public void notifyTextSubscribers() { // it was reported that this for some reason repaints all
    textSubscribers.forEach(TextSubscriber::textChanged);
  }

  public Set<Natur> getNaturSet() {
    return harmonySet.stream() //
        .map(myHarmony -> Natur.fromPitch(myScore.keySignature.tonic() + myHarmony.tonic())) //
        .collect(Collectors.toCollection(() -> EnumSet.noneOf(Natur.class)));
  }

  public MeasureCounter getMeasureCounter() {
    MeasureCounter myMeasureCounter = MeasureCounter.createFor(myScore);
    myMeasureCounter.setTraditional(GlobalSwitch.GLOBAL.firstMeasureOne); // myDisplayConfiguration.traditionalMeasureCounter
    return myMeasureCounter;
  }

  public DiatonicVariations getDiatonicVariations(boolean leaveTranspose) {
    Set<Variation> mySet = EnumSet.copyOf(inlayBuilder.variationSet);
    if (!leaveTranspose) {
      mySet.remove(Variation.TRANSPOSE);
      // mySet.remove(Variation.SWAP45);
    }
    return new DiatonicVariations(myScore.keySignature.diatonicScale(), mySet);
  }

  public void searchThread(ItemMatcher myItemMatcher) { // rename
    if (matcherEnabled || !frameGroup.isVisible())
      new Thread(() -> {
        myItemMatcher.limit = matcherLimit;
        myItemMatcher.all = !matcherUnique;
        MusedataIterator.over(musedataSet, prependMusedataVisitors(myItemMatcher));
        if (myItemMatcher.matchList.isEmpty())
          displayConfiguration.flashString("no matches for " + getTitle());
        else
          MatchDialog.browse(myItemMatcher.matchList);
      }).start();
    else {
      frameGroup.ensureVisible(Plugin.Criteria);
      JOptionPane.showMessageDialog(null, //
          myItemMatcher.getTitle() + "\n" + "Please enable search first.", //
          "Search bypassed", JOptionPane.INFORMATION_MESSAGE);
    }
  }

  public synchronized void saveBlocking() {
    displayConfiguration.flashString("save is not possible");
  }

  public void flatten(Voice myVoice) {
    flattenPolicy.getPolicy(this).accept(myVoice);
  }

  public String getTitle() {
    return "<override>";
  }

  public Theory getTheory() {
    return theoryType.getTheory(myScore.keySignature, myScore.keyMode());
  }

  public void setNoteEditor(NoteEditor noteEditor) {
    displayConfiguration.noteEditor = noteEditor;
    editorSubscribers.forEach(editorSubscriber -> editorSubscriber.noteEditorChanged(noteEditor));
  }

  public final List<MusedataVisitor> prependMusedataVisitors(MusedataVisitor... myVarargin) {
    List<MusedataVisitor> myList = new LinkedList<>();
    for (MusedataVisitor myMusedataVisitor : myVarargin)
      myList.add(myMusedataVisitor);
    myList.addAll(musedataVisitors);
    return myList;
  }

  public void runConditionerBuild(Collection<Musedata> mySet) {
    ConditionerBuild myConditionerBuild = new ConditionerBuild(keyModeSet, getNaturSet());
    myConditionerBuild.append(Conditioner.overrideStatic());
    conditionerSubscribers.forEach(myConditionerBuild::append);
    myConditionerBuild.append(myConditioner -> fireChange(0, myScore.ticks()));
    MusedataIterator.inThread(mySet, prependMusedataVisitors(myConditionerBuild));
  }

  public void updateCadenceLabels() {
    cadenceModel.updateCadenceLabels(getCadenceSheaf());
  }

  public KeyListener keyListener = new KeyAdapter() {
    @Override
    public void keyTyped(KeyEvent myKeyEvent) {
      switch (myKeyEvent.getKeyChar()) {
      case KeyEvent.VK_ESCAPE: // ??? this is only temporary
        towerBuilder.cancel();
        break;
      case ' ':
        AudioConfiguration myAudioConfiguration = audioModel.getAudioConfiguration(myScore.voices);
        audioModel.togglePlay(myAudioConfiguration);
        break;
      case 'f':
        auto_scroll = true;
        break;
      }
      if ((myKeyEvent.getModifiersEx() & InputEvent.CTRL_DOWN_MASK) == InputEvent.CTRL_DOWN_MASK) {
        switch (myKeyEvent.getKeyChar()) {
        case 1: // ctrl + a
          audioModel.selectAll();
          break;
        case 3: // ctrl + c
          towerBuilder.cancel();
          break;
        case 4: // ctrl + d
          GlobalSwitch.GLOBAL.debugFeaturesOn ^= GlobalSwitch.GLOBAL.debugFeaturesOn;
          requestTickedRepaint();
          break;
        case 16: // ctrl + p
          /** reserved by AbstractFrame */
          break;
        case 19: // ctrl + s
          saveBlocking();
          break;
        case 20: // ctrl + t
          // JOptionPane.
          try {
            String myString = JOptionPane.showInputDialog("ticks");
            if (myString != null) {
              int ticks = Integer.parseInt(myString);
              frameGroup.requestTicksVisible(ticks);
              audioModel.setSelectionStart(ticks);
            }
          } catch (Exception exception) {
            exception.printStackTrace();
          }
          break;
        case 23: // ctrl + w
          close();
          manualClose();
          break;
        case 24: { // ctrl + x (= cut)
          final int beg = audioModel.audio_ticks;
          final int end = audioModel.audio_stops;
          cut(beg, end);
          break;
        }
        default:
          System.out.println(" ctrl+char = " + (int) myKeyEvent.getKeyChar());
        }
      }
    }
  };
}

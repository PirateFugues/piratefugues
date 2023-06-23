// code by jph
package usr.pub.sch;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.sca.Floor;
import ch.alpine.tensor.sca.Round;
import eng.KeyMode;
import eng.Pitch;
import eng.PitchRange;
import eng.ScoreArray;
import sys.Filename;
import sys.gui.ImageExport;
import sys.io.FileUtils;
import sys.mat.IntRange;
import tmp.Manager;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Canon;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Repertoire;
import tpf.dep.Score;
import tpf.eng.mod.RepertoireModel;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.VoiceModel;
import tpf.eng.mus.ScoreArrays;
import tpf.eng.mus.ScoreMerge;
import tpf.gui.eng.NoteFlavor;
import tpf.gui.ttf.LyricsFont;
import tpf.gui.ttf.LyricsFonts;
import tpf.gui.win.AbstractFrame;
import tpf.gui.win.WindowType;
import tpf.plg.Plugin;
import tpf.plg.ScorePlugin;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import tpf.prj.cmp.Rating;
import tpf.prj.cmp.RatingResult;
import tpf.syn.Tower;
import tpf.syn.var.Variation;
import tpf.utl.lin.IvoryProgression;
import usr.dat.sum.CanonConstants;

/** used to generate videos for Schemellis Gesangbuch */
class TowerEvolution {
  final File root;
  final Score myMaster;
  final ScoreArray myMasterArray;
  final Score myScore;
  final ScoreModel myScoreModel;
  AbstractFrame myAbstractFrame;
  int ticks_unit;
  // ---
  final int subsize = 7;
  static final int imgwidth = 1096; // 1376; // 1096;
  // static final int imgwidth = 1376; // 1376;
  // static final int imgwidth = 1432;
  Scalar head = RationalScalar.of(7, 2);

  TowerEvolution(Tag myTag) {
    root = new File("/media/datahaki/data/TPF_material/matlab", myTag.title);
    root.mkdir();
    GlobalSwitch.open(root);
    myMaster = ScoreIO.read(myTag);
    myMasterArray = ScoreArrays.create(myMaster);
    myScore = ScoreIO.read(myTag);
    myScore.triad.clear();
    myScoreModel = new ScoreModel(new Manager(), myScore, Condition.scoremodelDefault);
    System.out.println(myScoreModel.getNaturSet());
    System.out.println(myScoreModel.keyModeSet);
    myScoreModel.towerBuilder.conditionSet.remove(Condition.Handling);
    System.out.println(myScoreModel.towerBuilder.conditionSet);
  }

  void init() {
    Canon myCanon = Canon.load(CanonConstants.Voices4Bach);
    // Canon myCanon = Canon.load("ComposerBach");
    // Canon myCanon = Canon.load("Voices4Medium");
    // Canon myCanon = Canon.load("Voices4Tiny");
    myScoreModel.musedataSet.addAll(myCanon.musedataSet);
    // System.out.println();
    if (Conditioner.getInstance().isEmpty())
      Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), myScoreModel.getNaturSet(), myScoreModel.musedataSet);
    // ---
    final int voices = myScore.voices();
    myScoreModel.setBlank(8);
    myScoreModel.towerBuilder.voiceSpice.setVoiceBlock(0, true);
    myScoreModel.towerBuilder.voiceSpice.setVoiceBlock(voices - 1, true);
    for (int voice : new int[] { 1 }) { // 1, 2
      for (int ticks : IntRange.positive(myMasterArray.ticks())) {
        Pitch myPitch = myMasterArray.getPitch(voice, ticks);
        if (myPitch != null && myPitch.isHits() == false) {
          // myScoreModel.myTowerBuilder.myManualSpice.setInstruction(ticks, voice, Instruction.HOLD);
        }
      }
    }
    myScoreModel.towerBuilder.manualSpice.extraTicks.addAll( //
        new IntRange(myScore.entry().get(), myScore.ticks()).stream() //
            .filter(myInt -> myInt % 2 == 0) //
            .boxed() //
            .collect(Collectors.toList()));
    myScoreModel.towerBuilder.manualSpice.extraTicks.addAll(myMasterArray.getAlts(0, myMasterArray.ticks()));
    // myScoreModel.myTowerBuilder.abort_on = 1000;
    // for (int voice : new int[] { 1, 2 }) {
    for (int voice : new IntRange(1, voices - 1)) {
      PitchRange myPitchRange = myScore.voices.get(voice).getPitchRange().get();
      myScore.voices.get(voice).clear();
      myScoreModel.voiceModelList.get(voice).pitchRange = myPitchRange;
    }
    // ---
    myScoreModel.displayConfiguration.noteFlavor = NoteFlavor.MODERN;
    myScoreModel.displayConfiguration.beamDepth = 0;
    myScoreModel.displayConfiguration.stemHeight = 5;
    myScoreModel.displayConfiguration.beamSlopeDamping = 5;
    // ---
    myScoreModel.displayConfiguration.colorSaturation = 10;
    myScoreModel.displayConfiguration.colorValue = 5;
    myScoreModel.displayConfiguration.colorGradient = 7;
    // ---
    LyricsFont myLyricsFont;
    // myLyricsFont = LyricsFont.valueOf("Breitkopf Fraktur");
    // myLyricsFont = LyricsFont.valueOf("Mf Queen Leela");
    // myLyricsFont = LyricsFont.valueOf("Landliebe");
    myLyricsFont = LyricsFonts.valueOf("Sevillana");
    // myLyricsFont = LyricsFont.valueOf("Lobster Two");
    // myLyricsFont = LyricsFont.valueOf("Grand Hotel");
    myScoreModel.displayConfiguration.lyricsFont = myLyricsFont;
    // myScoreModel.myDisplayConfiguration.lyricsMagnify = 2;
    // myScoreModel.myIvoryProgression.setDeltaIvoryList(IvoryProgression.empty);
    // myScoreModel.myIvoryProgression.setDeltaIvoryList(IvoryProgression.sekunde_bi);
    myScoreModel.ivoryProgression.setDeltaIvoryList(IvoryProgression.terz_bi);
    // myScoreModel.myIvoryProgression.setDeltaIvoryList(IvoryProgression.quarte_bi);
    // ---
    myScoreModel.displayConfiguration.extension = false;
    // ---
    myAbstractFrame = WindowType.customizedFrame("edit", myScoreModel, EnumSet.of(Plugin.Tower));
    final int zoom = 3;
    myAbstractFrame.setZoom(zoom);
    ticks_unit = ScorePlugin.getTicks_unit(zoom, myScore.measure());
    // System.out.println("ticks_unit == "+ticks_unit);
    // myScoreModel.myVoiceModelList.get(1).myPitchRange = new PitchRange(-24, 24); //myP1;
    // myScoreModel.myVoiceModelList.get(2).myPitchRange =new PitchRange(-24, 24); // myP2; // new PitchRange(-24, 24);
  }

  List<File> process(int mouse_ticks) {
    myScoreModel.towerBuilder.limit_ticks = Math.min(mouse_ticks + 4 * myScore.measure(), myScore.ticks());
    ScoreArray myScoreArray = ScoreArrays.create(myScore);
    myScoreArray = myMasterArray.extract(0, mouse_ticks).concat(myScoreArray.extract(mouse_ticks, myScoreArray.ticks()));
    new ScoreMerge(myScoreArray).updateVoices(myScore);
    myScoreModel.fireChange(0, myScore.ticks());
    // ---
    // this usually is ... -1
    final int start = Math.max(myScore.entry().get(), mouse_ticks - 1); // - 1
    System.out.println("START " + start);
    myScoreModel.towerBuilder.abort_on = 15000;
    myScoreModel.towerBuilder.blockForward(start, null);
    if (myScoreModel.towerBuilder.canStepForward()) {
      try {
        Tower myTower = myScoreModel.towerBuilder.stack_peek();
        RatingResult myRatingResult = myTower.ratingMap.get(Rating.VoiceCoverage);
        int length = myRatingResult.length;
        myRatingResult.selection_end = Math.min(250, length);
        myTower.ratingChanged();
        myTower.stackBuilder.stack_push(myTower.createFromFilter());
        myScoreModel.towerBuilder.abort_on = 32000;
        myScoreModel.towerBuilder.blockForward(Integer.MIN_VALUE, null);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    }
    // ---
    List<File> myReturn = new LinkedList<>();
    Tower myTower = null;
    List<ScoreArray> myList = null;
    {
      if (!myScoreModel.towerModel.myTowerMap.isEmpty()) {
        myTower = myScoreModel.towerModel.getTowerOver(start);
        // myTower = myScoreModel.myTowerBuilder.myStack_peek();
        myList = new ArrayList<>(myTower.ratingMap.get(Rating.VoiceCoverage).list);
        int size = myList.size();
        myList = myList.subList(0, Math.min(Math.max(subsize, size / 10), size));
        Collections.shuffle(myList);
        myList = myList.subList(0, Math.min(subsize, size));
      }
    }
    for (int count : IntRange.positive(subsize)) { // myIndex
      final int global = (mouse_ticks - myScore.entry().get()) * subsize + count;
      try {
        if (myTower != null && 0 < myTower.getFilterSize()) {
          int index = Math.min(count, myList.size() - 1);
          myTower.selected_index = myTower.getFinalList().indexOf(myList.get(index));
          // ---
          for (int voice : IntRange.positive(myMaster.voices()))
            myScore.voices.get(voice).motif.putAll(myMaster.voices.get(voice).motif);
          // myScoreModel.requestTickedRepaint();
          myScoreModel.towerModel.install(myTower);
          // ---
          Repertoire myRepertoire = myScore.getRepertoire();
          RepertoireModel myRepertoireModel = new RepertoireModel(myRepertoire, myScoreModel.getDiatonicVariations(false),
              myScoreModel.inlayBuilder.variationSet.contains(Variation.SWAP45));
          for (VoiceModel myVoiceModel : myScoreModel.voiceModelList)
            if (myVoiceModel.myInlayMap.isEmpty())
              myRepertoireModel.factor(myVoiceModel.voice); // this flattens
        }
      } catch (Exception exception) {
        exception.printStackTrace();
      }
      Scalar fraction = RationalScalar.of(count * ticks_unit, subsize);
      int left = Math.max(0, (mouse_ticks - Floor.intValueExact(head.multiply(RealScalar.of(myScore.measure())))) * ticks_unit + Round.intValueExact(fraction));
      left = Math.min(myScore.ticks() * ticks_unit - imgwidth, left);
      BufferedImage bufferedImage = myAbstractFrame.getAbstractPlugin().getImage(left, imgwidth);
      int width = bufferedImage.getWidth();
      int height = bufferedImage.getHeight();
      File file = new File(root, String.format("t%06d.png", global));
      ImageExport.of( //
          file, //
          bufferedImage.getSubimage(0, 0, Math.floorDiv(width, 8) * 8, Math.floorDiv(height, 8) * 8));
      myReturn.add(file);
      System.out.println(file.getName());
    }
    if (myTower != null) {
      myScoreModel.towerBuilder.stepBack();
      myScoreModel.towerBuilder.stepBack();
      myScoreModel.towerBuilder.stepBack();
      myScoreModel.towerBuilder.stepBack();
      myScoreModel.towerModel.deinstall(myTower);
      // System.out.println("ISEMPTY ? == TRUE == " + myScoreModel.myTowerModel.isEmpty());
    }
    return myReturn;
  }

  void append(int i) {
    // final int global = (myScore.ticks() - myScore.entry().get()) * subsize + count;
    List<File> myList = Arrays.asList(root.listFiles());
    Collections.sort(myList);
    File myFile = myList.get(myList.size() - 1);
    Filename myFilename = new Filename(myFile);
    final int last = Integer.parseInt(myFilename.title().substring(1));
    for (int count : IntRange.positive(i * subsize))
      try {
        FileUtils.copyFileIfDifferent(myFile, new File(root, String.format("t%06d.png", last + 1 + count)));
      } catch (Exception myException) {
        myException.printStackTrace();
      }
  }

  void shutdown() {
    myScoreModel.destroy();
  }

  public static void main(String[] args) {
    Tag myTag = Tag.findByTitle("sch0468");
    TowerEvolution myTowerEvolution = new TowerEvolution(myTag);
    myTowerEvolution.init();
    int beg = 101; //
    beg = myTowerEvolution.myScore.entry().get();
    int finish = myTowerEvolution.myScore.ticks();
    for (int ticks : new IntRange(beg, finish))
      myTowerEvolution.process(ticks);
    myTowerEvolution.append(8);
    // DesktopHelper.open(myList.get(0));
    // myTowerEvolution.process(30);
    myTowerEvolution.shutdown();
  }
}

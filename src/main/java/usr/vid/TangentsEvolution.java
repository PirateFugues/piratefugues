// code by jph
package usr.vid;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

import sys.Manager;
import sys.col.Colors;
import sys.gui.ImageExport;
import sys.mat.IntRange;
import tpf.Local;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.KeyMode;
import tpf.eng.Note;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.VoiceModel;
import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;
import tpf.gui.Offscreen;
import tpf.plg.Plugin;
import tpf.plg.ScorePlugin;
import tpf.plg.edt.FlattenPolicy;
import tpf.plg.edt.UniformFlatten;
import tpf.prj.bas.Condition;
import tpf.syn.InlayBuffer;
import tpf.syn.Torrent;

class TangentsEvolution {
  static final File root = Local.getInstance().dumpOf(TangentsEvolution.class);
  // ---
  final Score mySrc;
  final Score myDst;
  final ScoreModel myScoreModel;
  final int measure;
  final int mInView;
  final int steps;

  TangentsEvolution(final Tag myTag, Score mySrc, Score myDst, KeyMode myKeyMode, int mInView) {
    this.mySrc = mySrc;
    this.myDst = myDst;
    myScoreModel = new ScoreModel(new Manager(), myDst, Condition.scoremodelDefault);
    // myScoreModel.myKeyMode = myKeyMode;
    myScoreModel.flattenPolicy = FlattenPolicy.mutual;
    measure = mySrc.measure();
    this.mInView = mInView;
    steps = (mInView - 2) * measure;
    // ---
    // the code below was commented out without checking the consequences!
    // if (Conditioner.getInstance().isEmpty())
    // Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), myScoreModel.getNaturSet(),
    // Musedata.valuesOf(new String[] { //
    // // ---
    // "Bach_WellTemperedClavier1", //
    // "Bach_WellTemperedClavier1", //
    // "Bach_ThreePartSinfonias", //
    // "Bach_ViolinKeyboardSonatas", //
    // "Misc_Grieg", //
    // "Mendelssohn_Op35" }) //
    // );
    // ---
    for (Voice myVoice : mySrc.voices)
      UniformFlatten.applyTo(myVoice);
    // ---
    myDst.clearVoices();
    // myDst.clearRepertoire();
    // ---
    System.out.println("framerate = " + 1 / mySrc.seconds(1));
    // System.exit(0);
  }

  public void compile() {
    // final Attributes myAttributes = myDst.myAttributes;
    // final Attributes myInserted = new Attributes();
    // myInserted.myColor = Colors.gold;
    final int total = mySrc.ticks();
    BufferedImage myBufferedImage = null;
    for (int ticks = mySrc.entry().orElse(0); ticks < total; ++ticks) {
      if (ticks % 10 == 0)
        System.out.println("ticks " + ticks + "/" + total);
      Set<Integer> mySet = new HashSet<>();
      {
        int voice = 0;
        for (Voice myVoice : mySrc.voices) {
          Note myNote = myVoice.getNote(ticks, true);
          if (myNote != null) {
            VoiceModel myVoiceModel = myScoreModel.voiceModelList.get(voice);
            if (myVoiceModel.installNote(ticks, myNote)) { // , myAttributes
              myScoreModel.flatten(myVoiceModel.voice);
              mySet.add(voice);
            }
          }
          ++voice;
        }
      }
      // TangentsBundle myTangentsBundle = new TangentsBundle();
      int voice = 0;
      for (Voice myVoice : myDst.voices) {
        if (mySet.contains(voice)) {
          int last = myVoice.ticks();
          if (0 < last) {
            Entry<Integer, Torrent> myEntry = mySrc.voices.get(voice).getEntryOver(last);
            if (myEntry != null) {
              Torrent myTorrent = myEntry.getValue();
              int begin = myTorrent.getIndexOfNoteAt(last - myEntry.getKey(), true);
              if (0 <= begin) {
                List<Note> myList = myTorrent.list.subList(begin, myTorrent.list.size());
                // System.out.println("index " + index);
                // Tangents myTangents = myScoreModel.myTangents;
                // THIS IS NOW BROKEN!
                // Tangents myTransit = null; // myTangents.getTransit(myDst.myDivision, myDst.myRepertoire.myAttributes, myVoice, ticks);
                InlayBuffer myInlayBuffer = new InlayBuffer();
                // myTangents.extendAt(myInlayBuffer, myDst.myDivision, myVoice, last, myTransit, myDst.myKeySignature.myDiatonicScale, false);
                int max = 0;
                for (Torrent myDstTorrent : myInlayBuffer) {
                  int cmp = 0;
                  for (Note myNote : myDstTorrent.list) {
                    if (cmp < myList.size()) {
                      Note myRef = myList.get(cmp);
                      if (myRef.getTone().ivory().equals(myNote.getTone().ivory()) && myRef.getTicks() == myNote.getTicks()) {
                        // void
                      } else
                        break;
                    } else
                      break;
                    ++cmp;
                  }
                  max = Math.max(cmp, max);
                }
                if (0 < max) {
                  VoiceModel myVoiceModel = myScoreModel.voiceModelList.get(voice);
                  myVoiceModel.installTorrent(last, Torrent.from(myList.subList(0, max))); // , myInserted
                }
              }
            }
          }
        }
        ++voice;
      }
      // ---
      if (true) {
        int beg = Math.max(0, Math.floorDiv(ticks - measure, steps) * steps);
        int zoom = 2;
        int ticks_unit = ScorePlugin.getTicks_unit(zoom, measure);
        myBufferedImage = Offscreen.scoreView(new Manager(), myDst, zoom, Plugin.Tower, beg, beg + mInView * measure, true); // not sure what's the problem here
        Graphics2D myGraphics = myBufferedImage.createGraphics();
        myGraphics.setColor(Colors.alpha064(Color.lightGray));
        myGraphics.fillRect((ticks - beg) * ticks_unit, 0, ticks_unit, myBufferedImage.getHeight());
        store(myBufferedImage, ticks);
        // File myFile = new File(dir, String.format("t%04d.png", offset + ticks));
        // int width = myBufferedImage.getWidth();
        // int height = myBufferedImage.getHeight();
        // // System.out.println(myFile);
        // ImageFile.store(myBufferedImage.getSubimage(0, 0, IntegerMath.floorDiv(width, 8) * 8, IntegerMath.floorDiv(height, 8) * 8), myFile);
      }
      // if (10 < ticks)
      // break;
    }
    // Format.MIDI.putScore(myDst); //
    if (myBufferedImage != null)
      for (int count : new IntRange(2 * measure))
        store(myBufferedImage, total + count);
  }

  void store(BufferedImage bufferedImage, int ticks) {
    final int offset = 100;
    File file = new File(root, String.format("t%04d.png", offset + ticks));
    int width = bufferedImage.getWidth();
    int height = bufferedImage.getHeight();
    // System.out.println(myFile);
    ImageExport.of( //
        file, bufferedImage.getSubimage(0, 0, //
            Math.floorDiv(width, 8) * 8, //
            Math.floorDiv(height, 8) * 8));
  }

  public void goodBye() {
    myScoreModel.destroy();
  }

  public static TangentsEvolution create(Tag myTag, KeyMode myKeyMode, int asd) {
    return null;
  }

  public static void main(String[] args) {
    Tag myTag = Tag.findByTitle("choral262j");
    KeyMode myKeyMode = KeyMode.Ionian;
    // ---
    Score myScore = ScoreIO.read(myTag);
    Score myCopy = ScoreIO.read(myTag);
    TangentsEvolution myTangentsEvolution = new TangentsEvolution(myTag, myScore, myCopy, myKeyMode, 4);
    myTangentsEvolution.compile();
    myTangentsEvolution.goodBye();
  }
}

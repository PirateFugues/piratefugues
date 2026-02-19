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

import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.scr.UniformFlatten;
import sys.dat.Manager;
import sys.gui.ImageExport;
import sys.mat.IntRange;
import tpf.cfg.LocalStatic;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.VoiceModel;
import tpf.gui.Colors;
import tpf.gui.Offscreen;
import tpf.plg.Plugin;
import tpf.plg.ScorePlugin;
import tpf.plg.edt.FlattenPolicy;
import tpf.prj.bas.Condition;
import tpf.syn.InlayBuffer;

class TangentsEvolution {
  static final File root = LocalStatic.dumpOf(TangentsEvolution.class);
  // ---
  final Score mySrc;
  final Score myDst;
  final ScoreModel scoreModel;
  final int measure;
  final int mInView;
  final int steps;

  TangentsEvolution(final Tag tag, Score mySrc, Score myDst, KeyMode keyMode, int mInView) {
    this.mySrc = mySrc;
    this.myDst = myDst;
    scoreModel = new ScoreModel(new Manager(), myDst, Condition.scoremodelDefault);
    // myScoreModel.myKeyMode = myKeyMode;
    scoreModel.flattenPolicy = FlattenPolicy.mutual;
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
    System.out.println("framerate = " + mySrc.seconds(1).reciprocal());
    // System.exit(0);
  }

  public void compile() {
    // final Attributes myAttributes = myDst.myAttributes;
    // final Attributes myInserted = new Attributes();
    // myInserted.myColor = Colors.gold;
    final int total = mySrc.ticks();
    BufferedImage bufferedImage = null;
    for (int ticks = mySrc.entry().orElse(0); ticks < total; ++ticks) {
      if (ticks % 10 == 0)
        System.out.println("ticks " + ticks + "/" + total);
      Set<Integer> mySet = new HashSet<>();
      {
        int voice = 0;
        for (Voice myVoice : mySrc.voices) {
          Note note = myVoice.getNote(ticks, true);
          if (note != null) {
            VoiceModel myVoiceModel = scoreModel.voiceModelList.get(voice);
            if (myVoiceModel.installNote(ticks, note)) { // , myAttributes
              scoreModel.flatten(myVoiceModel.voice);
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
            Entry<Integer, Torrent> entry = mySrc.voices.get(voice).getEntryOver(last);
            if (entry != null) {
              Torrent torrent = entry.getValue();
              int begin = torrent.getIndexOfNoteAt(last - entry.getKey(), true);
              if (0 <= begin) {
                List<Note> list = torrent.list.subList(begin, torrent.list.size());
                // System.out.println("index " + index);
                // Tangents myTangents = myScoreModel.myTangents;
                // THIS IS NOW BROKEN!
                // Tangents myTransit = null; // myTangents.getTransit(myDst.myDivision, myDst.myRepertoire.myAttributes, myVoice, ticks);
                InlayBuffer myInlayBuffer = new InlayBuffer();
                // myTangents.extendAt(myInlayBuffer, myDst.myDivision, myVoice, last, myTransit, myDst.myKeySignature.myDiatonicScale, false);
                int max = 0;
                for (Torrent myDstTorrent : myInlayBuffer) {
                  int cmp = 0;
                  for (Note note : myDstTorrent.list) {
                    if (cmp < list.size()) {
                      Note myRef = list.get(cmp);
                      if (myRef.tone().ivory().equals(note.tone().ivory()) && myRef.ticks() == note.ticks()) {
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
                  VoiceModel voiceModel = scoreModel.voiceModelList.get(voice);
                  voiceModel.installTorrent(last, Torrent.from(list.subList(0, max))); // , myInserted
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
        bufferedImage = Offscreen.scoreView(new Manager(), myDst, zoom, Plugin.Tower, beg, beg + mInView * measure, true); // not sure what's the problem here
        Graphics2D graphics = bufferedImage.createGraphics();
        graphics.setColor(Colors.alpha064(Color.lightGray));
        graphics.fillRect((ticks - beg) * ticks_unit, 0, ticks_unit, bufferedImage.getHeight());
        graphics.dispose();
        store(bufferedImage, ticks);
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
    if (bufferedImage != null)
      for (int count : IntRange.positive(2 * measure))
        store(bufferedImage, total + count);
  }

  void store(BufferedImage bufferedImage, int ticks) {
    final int offset = 100;
    File file = new File(root, String.format("t%04d.png", offset + ticks));
    int width = bufferedImage.getWidth();
    int height = bufferedImage.getHeight();
    // System.out.println(myFile);
    ImageExport.of( //
        file.toPath(), bufferedImage.getSubimage(0, 0, //
            Math.floorDiv(width, 8) * 8, //
            Math.floorDiv(height, 8) * 8));
  }

  public void goodBye() {
    scoreModel.destroy();
  }

  public static TangentsEvolution create(Tag tag, KeyMode keyMode, int asd) {
    return null;
  }

  public static void main(String[] args) {
    Tag tag = Tag.findByTitle("choral262j");
    KeyMode keyMode = KeyMode.IONIAN;
    // ---
    Score score = TagIO.read(tag);
    Score copy = TagIO.read(tag);
    TangentsEvolution tangentsEvolution = new TangentsEvolution(tag, score, copy, keyMode, 4);
    tangentsEvolution.compile();
    tangentsEvolution.goodBye();
  }
}

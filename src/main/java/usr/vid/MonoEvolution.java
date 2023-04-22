// code by jph
package usr.vid;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.EnumSet;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

import mid.Midi;
import sys.col.Colors;
import sys.gui.ImageExport;
import sys.mat.IntRange;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.KeyMode;
import tpf.eng.Note;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
import tpf.eng.mus.Attributes;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.Voice;
import tpf.gui.eng.NoteFlavor;
import tpf.gui.win.AbstractFrame;
import tpf.gui.win.WindowType;
import tpf.plg.Plugin;
import tpf.plg.ScorePlugin;
import tpf.plg.edt.FlattenPolicy;
import tpf.plg.edt.UniformFlatten;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import tpf.syn.Torrent;
import tpf.utl.lin.Bridge;
import tpf.utl.lin.Bridges;
import tpf.utl.lin.IvoryProgression;

// 16 / 9 = 1.777778
// 1920 / 1080 = 1.777778
class MonoEvolution {
  final Score mySrc;
  final Score myDst;
  final IvoryProgression myMonoProgression;
  final SortedMap<ScoreEntry, NoteVelocity> mySortedMap = new TreeMap<>();

  public MonoEvolution(Score mySrc, Score myDst) {
    this.mySrc = mySrc;
    this.myDst = myDst;
    myMonoProgression = new IvoryProgression();
    myMonoProgression.setDeltaIvoryList(IvoryProgression.sekunde_bi);
    myMonoProgression.setDeltaTicksList(mySrc.division.getList());
    myMonoProgression.update(mySrc);
    // myDst.mySourceTag = new Tag(Musedata.Selfmade, "some");
    // ---
    myDst.clearVoices();
  }

  public void add(final int ticks_offset) {
    for (Bridges myBridges : myMonoProgression.myBridgesList) {
      int delta_ticks = myBridges.delta_ticks;
      int delta_ivory = myBridges.delta_ivory;
      // System.out.println(myBridges);
      if (myBridges.navigableMap.containsKey(ticks_offset)) {
        List<Bridge> myEntryVal = myBridges.navigableMap.get(ticks_offset);
        for (Bridge myBridge : myEntryVal)
          if (2 < myBridge.list.size()) {
            int ticks = ticks_offset;
            int ivory = myBridge.ivory;
            int span = (myBridge.list.size() - 1) * delta_ticks;
            for (int voice : myBridge.list) {
              Note myNote = mySrc.voices.get(voice).getNote(ticks, true);
              boolean myBoolean = myNote.getTone().ivory().ivory() == ivory;
              if (!myBoolean)
                throw new RuntimeException();
              final ScoreEntry myScoreEntry = new ScoreEntry(ticks, voice);
              {
                NoteVelocity myNoteVelocity = new NoteVelocity();
                myNoteVelocity.myNote = myNote;
                myNoteVelocity.velocity = Midi.crop(Math.max(myNoteVelocity.velocity, 70 + span));
                // myNoteVelocity.myColor = something was deleted here!
                if (mySortedMap.containsKey(myScoreEntry)) {
                  NoteVelocity myExist = mySortedMap.get(myScoreEntry);
                  if (myExist.velocity < myNoteVelocity.velocity)
                    mySortedMap.put(myScoreEntry, myNoteVelocity);
                } else
                  mySortedMap.put(myScoreEntry, myNoteVelocity);
              }
              // ---
              Voice myVoice = myDst.voices.get(myScoreEntry.voice());
              // ---
              Note myOver = myVoice.getNote(myScoreEntry.ticks(), true);
              if (myOver == null)
                myVoice.navigableMap.put(myScoreEntry.ticks(), getTorrent(mySortedMap.get(myScoreEntry)));
              ticks += delta_ticks;
              ivory += delta_ivory;
            }
          }
      }
    }
    int voice = 0;
    for (Voice myVoice : mySrc.voices) {
      Note myNote = myVoice.getNote(ticks_offset, true);
      if (myNote != null) {
        ScoreEntry myScoreEntry = new ScoreEntry(ticks_offset, voice);
        if (!mySortedMap.containsKey(myScoreEntry)) {
          NoteVelocity myNoteVelocity = new NoteVelocity();
          myNoteVelocity.myNote = myNote;
          mySortedMap.put(myScoreEntry, myNoteVelocity);
          myDst.voices.get(myScoreEntry.voice()).navigableMap.put(myScoreEntry.ticks(), getTorrent(myNoteVelocity));
        }
      }
      ++voice;
    }
  }

  Torrent getTorrent(NoteVelocity myNoteVelocity) {
    Torrent myTorrent = new Torrent(getAttributes(myNoteVelocity));
    myTorrent.list.add(myNoteVelocity.myNote);
    return myTorrent;
  }

  Attributes getAttributes(NoteVelocity myNoteVelocity) {
    Attributes myAttributes = new Attributes();
    // int rgb = 255 - myNoteVelocity.velocity * 2;
    // myAttributes.myColor = new Color(rgb, rgb, rgb);
    // myAttributes.myColor = myNoteVelocity.myColor;
    // myAttributes.myPlayback = new Playback(myNoteVelocity.velocity);
    // myAttributes.myColor = Color.gray;
    return myAttributes;
  }

  public static void main(String[] args) throws IOException {
    Tag myTag = Tag.findByTitle("sin02");
    MonoEvolution myMonoEvolution = new MonoEvolution(ScoreIO.read(myTag), ScoreIO.read(myTag));
    Score myScore = myMonoEvolution.myDst;
    ScoreModel scoreModel = TagModel.create(myTag, myScore, Condition.scoremodelDefault);
    // myScoreModel.myKeyMode = KeyMode.Aeolian;
    scoreModel.setBlank(8);
    scoreModel.displayConfiguration.extension = false;
    scoreModel.displayConfiguration.noteFlavor = NoteFlavor.MODERN;
    // myScoreModel.myDisplayConfiguration.tracking = false;
    scoreModel.flattenPolicy = FlattenPolicy.mutual;
    myScore.voices.forEach(scoreModel::flatten);
    // for (Voice myVoice : myScore)
    // myScoreModel.flatten(myVoice);
    // HcSvntDracones.fromModel(myScoreModel);
    if (Conditioner.getInstance().isEmpty())
      Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), scoreModel.getNaturSet(), scoreModel.musedataSet);
    System.out.println(scoreModel.getNaturSet());
    // init offscreen suite
    AbstractFrame myAbstractFrame = WindowType.customizedFrame("edit", scoreModel, EnumSet.of(Plugin.Editor));
    // myAbstractFrame.setPlugin();
    myAbstractFrame.setZoom(1);
    // ---
    int ticks_unit = ScorePlugin.getTicks_unit(1, myScore.measure());
    File dir = new File("put/img/out5");
    dir.mkdir();
    int left = 0;
    final int measure = myScore.measure();
    for (int ticks : new IntRange(myMonoEvolution.mySrc.ticks() + measure)) {
      myMonoEvolution.add(ticks);
      System.out.println(ticks);
      for (Voice myVoice : myScore.voices) {
        UniformFlatten.applyTo(myVoice);
        Attributes myAttributes = myMonoEvolution.getAttributes(null);
        myVoice.navigableMap.values().stream().forEach(myTorrent -> myTorrent.attributes = myAttributes);
      }
      // myScoreModel.flatten(myVoice);
      scoreModel.fireChange(0, myScore.ticks());
      if (left + 2 * measure <= ticks)
        left += 2 * measure;
      BufferedImage bufferedImage = myAbstractFrame.getAbstractPlugin().getImage(left * ticks_unit, 866);
      Graphics2D myGraphics = bufferedImage.createGraphics();
      myGraphics.setColor(Colors.alpha064(Color.lightGray));
      myGraphics.fillRect((ticks - left) * ticks_unit, 0, ticks_unit, bufferedImage.getHeight());
      int width = bufferedImage.getWidth();
      int height = bufferedImage.getHeight();
      // System.out.println(myFile);
      ImageExport.of( //
          new File(dir, String.format("t%04d.png", ticks)), //
          bufferedImage.getSubimage(0, 0, Math.floorDiv(width, 8) * 8, Math.floorDiv(height, 8) * 8));
    }
    scoreModel.destroy();
  }
}

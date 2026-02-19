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

import ch.alpine.midkit.Midi;
import ch.alpine.sonata.Attributes;
import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.scr.UniformFlatten;
import sys.gui.ImageExport;
import sys.mat.IntRange;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
import tpf.gui.Colors;
import tpf.gui.eng.NoteFlavor;
import tpf.gui.win.AbstractFrame;
import tpf.gui.win.WindowType;
import tpf.plg.Plugin;
import tpf.plg.ScorePlugin;
import tpf.plg.edt.FlattenPolicy;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import tpf.utl.lin.Bridge;
import tpf.utl.lin.Bridges;
import tpf.utl.lin.IvoryProgression;

// 16 / 9 = 1.777778
// 1920 / 1080 = 1.777778
class MonoEvolution {
  final Score mySrc;
  final Score myDst;
  final IvoryProgression myMonoProgression;
  final SortedMap<ScoreEntry, NoteVelocity> sortedMap = new TreeMap<>();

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
              Note note = mySrc.voices.get(voice).getNote(ticks, true);
              boolean myBoolean = note.tone().ivory().ivory() == ivory;
              if (!myBoolean)
                throw new RuntimeException();
              final ScoreEntry scoreEntry = new ScoreEntry(ticks, voice);
              {
                NoteVelocity noteVelocity = new NoteVelocity();
                noteVelocity.note = note;
                noteVelocity.velocity = Midi.clip7bit(Math.max(noteVelocity.velocity, 70 + span));
                // myNoteVelocity.myColor = something was deleted here!
                if (sortedMap.containsKey(scoreEntry)) {
                  NoteVelocity myExist = sortedMap.get(scoreEntry);
                  if (myExist.velocity < noteVelocity.velocity)
                    sortedMap.put(scoreEntry, noteVelocity);
                } else
                  sortedMap.put(scoreEntry, noteVelocity);
              }
              // ---
              Voice myVoice = myDst.voices.get(scoreEntry.voice());
              // ---
              Note myOver = myVoice.getNote(scoreEntry.ticks(), true);
              if (myOver == null)
                myVoice.navigableMap.put(scoreEntry.ticks(), getTorrent(sortedMap.get(scoreEntry)));
              ticks += delta_ticks;
              ivory += delta_ivory;
            }
          }
      }
    }
    int voice = 0;
    for (Voice myVoice : mySrc.voices) {
      Note note = myVoice.getNote(ticks_offset, true);
      if (note != null) {
        ScoreEntry scoreEntry = new ScoreEntry(ticks_offset, voice);
        if (!sortedMap.containsKey(scoreEntry)) {
          NoteVelocity noteVelocity = new NoteVelocity();
          noteVelocity.note = note;
          sortedMap.put(scoreEntry, noteVelocity);
          myDst.voices.get(scoreEntry.voice()).navigableMap.put(scoreEntry.ticks(), getTorrent(noteVelocity));
        }
      }
      ++voice;
    }
  }

  Torrent getTorrent(NoteVelocity noteVelocity) {
    Torrent torrent = new Torrent(getAttributes(noteVelocity));
    torrent.list.add(noteVelocity.note);
    return torrent;
  }

  Attributes getAttributes(NoteVelocity noteVelocity) {
    Attributes attributes = new Attributes();
    // int rgb = 255 - myNoteVelocity.velocity * 2;
    // myAttributes.myColor = new Color(rgb, rgb, rgb);
    // myAttributes.myColor = myNoteVelocity.myColor;
    // myAttributes.myPlayback = new Playback(myNoteVelocity.velocity);
    // myAttributes.myColor = Color.gray;
    return attributes;
  }

  public static void main(String[] args) throws IOException {
    Tag tag = Tag.findByTitle("sin02");
    MonoEvolution monoEvolution = new MonoEvolution(TagIO.read(tag), TagIO.read(tag));
    Score score = monoEvolution.myDst;
    ScoreModel scoreModel = TagModel.create(tag, score, Condition.scoremodelDefault);
    // myScoreModel.myKeyMode = KeyMode.Aeolian;
    scoreModel.setBlank(8);
    scoreModel.displayConfiguration.extension = false;
    scoreModel.displayConfiguration.noteFlavor = NoteFlavor.MODERN;
    // myScoreModel.myDisplayConfiguration.tracking = false;
    scoreModel.flattenPolicy = FlattenPolicy.mutual;
    score.voices.forEach(scoreModel::flatten);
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
    int ticks_unit = ScorePlugin.getTicks_unit(1, score.measure());
    File dir = new File("put/img/out5");
    dir.mkdir();
    int left = 0;
    final int measure = score.measure();
    for (int ticks : IntRange.positive(monoEvolution.mySrc.ticks() + measure)) {
      monoEvolution.add(ticks);
      System.out.println(ticks);
      for (Voice voice : score.voices) {
        UniformFlatten.applyTo(voice);
        Attributes myAttributes = monoEvolution.getAttributes(null);
        voice.navigableMap.values().forEach(myTorrent -> myTorrent.attributes = myAttributes);
      }
      // myScoreModel.flatten(myVoice);
      scoreModel.fireChange(0, score.ticks());
      if (left + 2 * measure <= ticks)
        left += 2 * measure;
      BufferedImage bufferedImage = myAbstractFrame.getAbstractPlugin().getImage(left * ticks_unit, 866);
      Graphics2D graphics = bufferedImage.createGraphics();
      graphics.setColor(Colors.alpha064(Color.lightGray));
      graphics.fillRect((ticks - left) * ticks_unit, 0, ticks_unit, bufferedImage.getHeight());
      graphics.dispose();
      int width = bufferedImage.getWidth();
      int height = bufferedImage.getHeight();
      // System.out.println(myFile);
      ImageExport.of( //
          new File(dir, String.format("t%04d.png", ticks)).toPath(), //
          bufferedImage.getSubimage(0, 0, Math.floorDiv(width, 8) * 8, Math.floorDiv(height, 8) * 8));
    }
    scoreModel.destroy();
  }
}

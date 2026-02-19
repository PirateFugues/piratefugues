// code by jph
package usr.vid;

import java.util.List;
import java.util.Map.Entry;
import java.util.SortedMap;
import java.util.TreeMap;

import ch.alpine.bridge.lang.SI;
import ch.alpine.midkit.Midi;
import ch.alpine.sonata.Attributes;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Score;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.utl.lin.Bridge;
import tpf.utl.lin.Bridges;
import tpf.utl.lin.IvoryProgression;

enum MonoAudit {
  ;
  public static void of(Score myScore) {
    IvoryProgression myMonoProgression = new IvoryProgression();
    myMonoProgression.setDeltaIvoryList(IvoryProgression.sekunde_bi);
    myMonoProgression.setDeltaTicksList(myScore.division.getList());
    myMonoProgression.update(myScore);
    SortedMap<ScoreEntry, NoteVelocity> mySortedMap = new TreeMap<>();
    for (Bridges myBridges : myMonoProgression.myBridgesList) {
      int delta_ticks = myBridges.delta_ticks;
      int delta_ivory = myBridges.delta_ivory;
      // System.out.println(myBridges);
      for (Entry<Integer, List<Bridge>> myEntry : myBridges.navigableMap.entrySet()) {
        for (Bridge myBridge : myEntry.getValue())
          if (2 < myBridge.list.size()) {
            int ticks = myEntry.getKey();
            int ivory = myBridge.ivory;
            int span = (myBridge.list.size() - 1) * delta_ticks;
            for (int voice : myBridge.list) {
              Note note = myScore.voices.get(voice).getNote(ticks, true);
              boolean myBoolean = note.tone().ivory().ivory() == ivory;
              if (!myBoolean)
                throw new RuntimeException();
              NoteVelocity myNoteVelocity = new NoteVelocity();
              myNoteVelocity.note = note;
              myNoteVelocity.velocity = Midi.clip7bit(Math.max(myNoteVelocity.velocity, 70 + span));
              ScoreEntry myScoreEntry = new ScoreEntry(ticks, voice);
              if (mySortedMap.containsKey(myScoreEntry)) {
                NoteVelocity myExist = mySortedMap.get(myScoreEntry);
                myExist.velocity = Math.max(myExist.velocity, myNoteVelocity.velocity);// schwanzvergleich
              } else
                mySortedMap.put(myScoreEntry, myNoteVelocity);
              ticks += delta_ticks;
              ivory += delta_ivory;
            }
          }
      }
    }
    int voice = 0;
    // Repertoire
    for (Voice myVoice : myScore.voices) {
      for (Entry<Integer, Note> myEntry : myVoice.getNoteMapAbsolute().entrySet()) {
        ScoreEntry myScoreEntry = new ScoreEntry(myEntry.getKey(), voice);
        if (!mySortedMap.containsKey(myScoreEntry)) {
          NoteVelocity myNoteVelocity = new NoteVelocity();
          myNoteVelocity.note = myEntry.getValue();
          mySortedMap.put(myScoreEntry, myNoteVelocity);
        }
      }
      myVoice.navigableMap.clear();
      ++voice;
    }
    System.out.println(myScore.allNotes().count());
    System.out.println(mySortedMap.size());
    for (Entry<ScoreEntry, NoteVelocity> myEntry : mySortedMap.entrySet()) {
      int vel = myEntry.getValue().velocity;
      int rgb = 255 - vel * 2;
      Attributes myAttributes = new Attributes(rgb);
      // myAttributes.myColor = new Color(rgb, rgb, rgb);
      // myAttributes.myPlayback = new Playback(vel);
      Torrent myTorrent = new Torrent(myAttributes);
      myTorrent.list.add(myEntry.getValue().note);
      myScore.voices.get(myEntry.getKey().voice()).navigableMap.put(myEntry.getKey().ticks(), myTorrent);
    }
    System.out.println(myScore.allNotes().count());
    //
    // Format.MIDI.putScore(new File("velmap.mid"), myScore, null);
    // myScore.mySourceTag = new Tag(Musedata.Selfmade, "some");
  }

  public static void main(String[] args) {
    Score myScore = TagIO.read(Tag.findByTitle("sin02"));
    myScore.bpm = SI.PER_MINUTE.quantity(144);
    MonoAudit.of(myScore);
    // ScoreModel myScoreModel = new ScoreModel(myScore, Condition.scoremodel_default);
    // myScoreModel.myKeyMode = KeyMode.aeolian;
    // myScoreModel.setBlank(8);
    // myScoreModel.myDisplayConfiguration.extension = false;
    // myScoreModel.myDisplayConfiguration.myRenderType = RenderType.Bezier;
    // myScoreModel.myMusedataSet.add(Musedata.Mendelssohn_Op35);
    // myScoreModel.myMusedataSet.add(Musedata.Bach_Organ);
    // // myScoreModel.myDisplayConfiguration.tracking = false;
    // myScoreModel.myFlattenPolicy = FlattenPolicy.mutual;
    // for (Voice myVoice : myScore)
    // myScoreModel.flatten(myVoice);
    // // HcSvntDracones.fromModel(myScoreModel);
    // if (Conditioner.instance.set.isEmpty())
    // Conditioner.quickStart(myScoreModel.getNaturSet(), myScoreModel.myMusedataSet);
    // System.out.println(myScoreModel.getNaturSet());
    // AbstractFrame myAbstractFrame = WindowType.COMPOSER.createFrame(myScoreModel);
    // myAbstractFrame.setPlugin(Plugin.EDITOR);
    // myAbstractFrame.setZoom(1);
    // myScoreModel.fireChange(0, myScore.ticks());
    // int ticks_unit = ScorePlugin.getTicks_unit(1, myScore.measure());
    // File dir = new File("put/img/out2");
    // dir.mkdir();
    // int left = 0;
    // for (int ticks = 0; ticks < myScore.ticks(); ++ticks) {
    // System.out.println(ticks);
    // if (left + 5 * myScore.measure() <= ticks)
    // left += 5 * myScore.measure();
    // BufferedImage myBufferedImage = myAbstractFrame.getAbstractPlugin().getImage(left * ticks_unit, 1293);
    // Graphics2D myGraphics = myBufferedImage.createGraphics();
    // myGraphics.setColor(Colors.alpha064(Color.lightGray));
    // myGraphics.fillRect((ticks - left) * ticks_unit, 0, ticks_unit, myBufferedImage.getHeight());
    // int width = myBufferedImage.getWidth();
    // int height = myBufferedImage.getHeight();
    // // System.out.println(myFile);
    // ImageFile.store(myBufferedImage.getSubimage(0, 0, IntegerMath.floorDiv(width, 8) * 8, IntegerMath.floorDiv(height, 8) * 8), //
    // new File(dir, String.format("t%04d.png", ticks)));
    // // ImageFile.store(myBufferedImage, );
    // // if (60 < ticks)
    // // break;
    // }
    // myScoreModel.close();
  }
  // static void store(BufferedImage myBufferedImage, int ticks, File myFile) {
  // // final int offset = 100;
  // File myFile = new File(dir, String.format("t%04d.png", offset + ticks));
  // }
}

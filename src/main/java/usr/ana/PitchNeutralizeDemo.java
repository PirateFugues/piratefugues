// code by jph
package usr.ana;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.EnumSet;

import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.tri.cho.ChordScoreEmit;
import sys.dat.Manager;
import sys.gui.ImageExport;
import sys.mat.IntRange;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.eng.mod.ScoreModel;
import tpf.gui.Colors;
import tpf.gui.eng.NoteFlavor;
import tpf.gui.win.AbstractFrame;
import tpf.gui.win.WindowType;
import tpf.mid.vst.PianoteqPreset;
import tpf.plg.Plugin;
import tpf.plg.ScorePlugin;
import tpf.plg.edt.FlattenPolicy;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;

// 16 / 9 = 1.777778
// 1920 / 1080 = 1.777778
enum PitchNeutralizeDemo {
  ;
  public static void main(String[] args) {
    Tag tag = Tag.findByTitle("bwv0846_2");
    Score myScore = ChordScoreEmit.neutralize(TagIO.read(tag), PianoteqPreset.getInstance().createChordScore(), 64);
    ScoreModel myScoreModel = new ScoreModel(new Manager(), myScore, Condition.scoremodelDefault);
    // myScoreModel.myKeyMode = KeyMode.Ionian;
    myScoreModel.setBlank(8);
    myScoreModel.displayConfiguration.extension = false;
    myScoreModel.displayConfiguration.noteFlavor = NoteFlavor.MODERN;
    // myScoreModel.myDisplayConfiguration.tracking = false;
    myScoreModel.flattenPolicy = FlattenPolicy.mutual;
    for (Voice myVoice : myScore.voices)
      myScoreModel.flatten(myVoice);
    // HcSvntDracones.fromModel(myScoreModel);
    if (Conditioner.getInstance().isEmpty())
      Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), myScoreModel.getNaturSet(), myScoreModel.musedataSet);
    System.out.println(myScoreModel.getNaturSet());
    // init offscreen suite
    AbstractFrame myAbstractFrame = WindowType.customizedFrame("tower", myScoreModel, EnumSet.of(Plugin.Tower));
    final int zoom = 2;
    myAbstractFrame.setZoom(zoom);
    // ---
    final int ticks_unit = ScorePlugin.getTicks_unit(zoom, myScore.measure());
    File dir = new File("put/img/out6");
    dir.mkdir();
    int left = 0;
    final int measure = myScore.measure();
    System.out.println("measure " + measure);
    // Format.MIDI.putScore(new File(myTag.myString + "neutral"), myScore, null);
    for (int ticks : IntRange.positive(myScore.ticks() + measure)) {
      System.out.println(ticks);
      // myScoreModel.flatten(myVoice);
      myScoreModel.fireChange(0, myScore.ticks());
      if (left + 2 * measure <= ticks)
        left += 2 * measure;
      BufferedImage bufferedImage = myAbstractFrame.getAbstractPlugin().getImage(left * ticks_unit, ticks_unit * 5 * measure / 2);
      Graphics2D graphics = bufferedImage.createGraphics();
      graphics.setColor(Colors.alpha064(Color.lightGray));
      graphics.fillRect((ticks - left) * ticks_unit, 0, ticks_unit, bufferedImage.getHeight());
      graphics.dispose();
      int width = bufferedImage.getWidth();
      int height = bufferedImage.getHeight();
      ImageExport.of( //
          new File(dir, String.format("t%04d.png", ticks)).toPath(), //
          bufferedImage.getSubimage(0, 0, Math.floorDiv(width, 8) * 8, Math.floorDiv(height, 8) * 8));
    }
    myScoreModel.destroy();
    System.out.println("deon!");
    // MidiSequence.createFrom(new VoicedSequence(myScore, myScore.myVoices));
  }
}

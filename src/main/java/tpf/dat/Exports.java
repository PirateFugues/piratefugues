// code by jph
package tpf.dat;

import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.function.BiFunction;

import javax.imageio.ImageIO;
import javax.sound.midi.Sequence;

import eng.Voice;
import eng.enc.Encoding;
import eng.enc.ScoreIO;
import eng.enc.api.ExportOptions;
import eng.enc.ly.LilypondConstants;
import eng.enc.ly.LilypondHeader;
import eng.enc.ly.LilypondScore;
import eng.enc.ly.LilypondWriter;
import eng.scr.Score;
import eng.seq.MidiListings;
import eng.seq.MidiSequence;
import eng.seq.PostponedSequence;
import eng.seq.RealtimeSequence;
import eng.seq.VoicedSequence;
import mid.Midi;
import sys.Filename;
import sys.ProcessManager;
import sys.col.ImageConvert;
import sys.gui.ImageExport;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.eng.mod.AudioConfiguration;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
import tpf.mid.vst.PianoteqPreset;
import tpf.utl.ext.LameBatch;
import tpf.utl.ext.Lilypond;
import tpf.utl.ext.Pianoteq;

// TODO TPF this class does too much
public enum Exports {
  ;
  public static void withUi(Encoding encoding, TagModel tagModel) {
    boolean accepted = true;
    // if (encoding.usesExportOptions()) {
    // Set<ExportParam> set = ExportParam.getRelevant(tagModel.myScore, encoding.getExportParams());
    // accepted &= showExportOptionsDialog(set, tagModel);
    // }
    if (accepted) {
      File file = withoutUi(encoding, tagModel.myScore, tagModel.sourceTag);
      GlobalSwitch.navigateTo(file);
    }
  }

  public static boolean showExportOptionsDialog(TagModel tagModel) {
    ExportOptions exportOptions = ExportOptions.natural(tagModel.myScore);
    // exportOptions.load(tagModel.sourceTag);
    // ExportOptionsDialog exportOptionsDialog = new ExportOptionsDialog(exportOptions, set, tagModel.sourceTag.toString());
    boolean accepted = true;
    // accepted =exportOptionsDialog.accepted;
    // if (accepted)
    // exportOptions.manifest(tagModel.sourceTag);
    return accepted;
  }

  public static File withoutUi(Encoding encoding, Score score, Tag sourceTag) {
    ExportOptions exportOptions = ExportOptions.natural(score);
    // if (encoding.usesExportOptions())
    // exportOptions.load(sourceTag);
    // ScoreIO.write(encoding, null, null, score, exportOptions)
    try {
      return ScoreIO.write(encoding, getFormatFile(encoding, ""), sourceTag.title, score, exportOptions);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    return null;
  }

  // TODO TPF extract to specialized class
  public static void lilypond1280x720(TagModel tagModel, int global_staff_size) {
    final Encoding encoding = Encoding.LILYPOND_PDF;
    ExportOptions exportOptions = ExportOptions.natural(tagModel.myScore);
    boolean accepted = true;
    // if (encoding.usesExportOptions()) {
    // // exportOptions.load(tagModel.sourceTag);
    // ExportOptionsDialog exportOptionsDialog = new ExportOptionsDialog( //
    // exportOptions, //
    // ExportParam.getRelevant(tagModel.myScore, encoding.getExportParams()), //
    // tagModel.sourceTag.toString());
    // accepted &= exportOptionsDialog.accepted;
    // // if (accepted)
    // // exportOptions.manifest(tagModel.sourceTag);
    // }
    if (accepted)
      try {
        File file = getImageFile(tagModel.sourceTag.title);
        file.mkdir();
        File lyFile = new File(file, tagModel.sourceTag.title + ".ly");
        LilypondHeader lilypondHeader = new LilypondHeader();
        lilypondHeader.global_staff_size = global_staff_size;
        lilypondHeader.copyright = true;
        lilypondHeader.paper.addAll(LilypondConstants.noMargins);
        {
          Score score = tagModel.myScore;
          LilypondWriter lilypondWriter = new LilypondWriter(lilypondHeader);
          LilypondScore lilypondScore = new LilypondScore(score, exportOptions);
          lilypondWriter.tocItem(score);
          lilypondWriter.append(lilypondScore);
          try (Writer myWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            myWriter.write(lilypondWriter.getString());
          }
        }
        // ---
        Lilypond lilypond = new Lilypond(lyFile);
        // myLilypond.preview = true;
        lilypond.png = true;
        lilypond.setResolutionFor1280x720();
        // myLilypond.setResolutionFor720x1280();
        lilypond.compile(GlobalSwitch.GLOBAL.lilypond.toString());
        for (File myOut : lilypond.getFiles()) {
          Filename filename = new Filename(myOut);
          if (filename.hasExtension("png"))
            try {
              BufferedImage bufferedImage = ImageConvert.apply(ImageIO.read(myOut), ImageConvert.makeWhiteTransparent(.5));
              ImageExport.of(filename.withExtension("alpha.png"), bufferedImage);
            } catch (Exception exception) {
              exception.printStackTrace();
            }
        }
        GlobalSwitch.navigateTo(lyFile);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
  }

  public static File getFormatFile(Encoding encoding, String string) {
    return new File(LocalStatic.getExportBranch(encoding.toString()), string);
  }

  public static File getImageFile(String string) {
    return new File(LocalStatic.getExportBranch("images"), string);
  }

  public static void pianoteq(ScoreModel scoreModel, String folder, String title) {
    File dir = getFormatFile(Encoding.MIDI, folder);
    dir.mkdir();
    AudioConfiguration audioConfiguration = scoreModel.audioModel.getAudioConfiguration(scoreModel.myScore.voices);
    MidiSequence midiSequence = scoreModel.audioModel.getSequence(audioConfiguration, PostponedSequence::create);
    File file = new File(dir, title + ".mid");
    try {
      Sequence sequence = MidiSequence.createFrom(midiSequence);
      Midi.write(sequence, file);
      MidiListings.defaultExportHtml(file);
      List<ProcessBuilder> list = new LinkedList<>();
      list.add(new Pianoteq().midi2wav(file, PianoteqPreset.getInstance(), folder));
      list.add(new LameBatch().getProcessBuilder(LameBatch.quality_default, folder, scoreModel.myScore));
      ProcessManager processManager = new ProcessManager(list);
      processManager.executeSafeWaitFor(file);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    GlobalSwitch.open(dir);
  }

  public static void midis(ScoreModel scoreModel, String folder, String title) {
    File dir = getFormatFile(Encoding.MIDI, folder);
    dir.mkdir();
    Map<String, BiFunction<Score, List<Voice>, MidiSequence>> biFunctions = new TreeMap<>();
    biFunctions.put("postponed", PostponedSequence::create);
    biFunctions.put("realtime", RealtimeSequence::create);
    biFunctions.put("voiced", VoicedSequence::create);
    for (Entry<String, BiFunction<Score, List<Voice>, MidiSequence>> entry : biFunctions.entrySet()) {
      AudioConfiguration audioConfiguration = scoreModel.audioModel.getAudioConfiguration(scoreModel.myScore.voices);
      MidiSequence midiSequence = scoreModel.audioModel.getSequence(audioConfiguration, entry.getValue());
      try {
        File file = new File(dir, title + "_" + entry.getKey() + ".mid");
        Sequence sequence = MidiSequence.createFrom(midiSequence);
        Midi.write(sequence, file);
        MidiListings.defaultExportHtml(file);
        {
          // final StringBuilder myStringBuilder = new StringBuilder();
          // Pianoteq myPianoteqBatch = new Pianoteq();
          // if (myPianoteqBatch.isAvailable())
          { // obviously this is work in progress
            // myPianoteqBatch.appendBatch(myStringBuilder, myFile, PianoteqPreset.getInstance(), myFolder);
            // // ---
            // LameBatch myLameBatch = new LameBatch();
            // if (myLameBatch.isAvailable())
            // myLameBatch.appendBatch(myStringBuilder, PianoteqPreset.getInstance().myLame, myFolder, myScoreModel.myScore);
            // // ---
            // File myBatchFile = new Filename(myFile).withExtension("bat");
            // BinaryFile.write(myBatchFile, myStringBuilder.toString().getBytes());
          }
        }
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    }
    GlobalSwitch.open(dir);
  }
}

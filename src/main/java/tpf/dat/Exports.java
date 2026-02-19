// code by jph
package tpf.dat;

import java.io.File;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.function.BiFunction;

import javax.sound.midi.Sequence;

import ch.alpine.midkit.Midi;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.enc.ly.LilypondParam;
import ch.alpine.sonata.mid.cmp.AudioConfiguration;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.seq.MidiListings;
import ch.alpine.sonata.seq.MidiSequence;
import ch.alpine.sonata.seq.PostponedSequence;
import ch.alpine.sonata.seq.RealtimeSequence;
import ch.alpine.sonata.seq.VoicedSequence;
import sys.ProcessManager;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
import tpf.mid.vst.PianoteqPreset;
import tpf.utl.ext.LameBatch;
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
    // ExportOptions exportOptions = ExportOptions.natural(tagModel.myScore);
    // exportOptions.load(tagModel.sourceTag);
    // ExportOptionsDialog exportOptionsDialog = new ExportOptionsDialog(exportOptions, set, tagModel.sourceTag.toString());
    boolean accepted = true;
    // accepted =exportOptionsDialog.accepted;
    // if (accepted)
    // exportOptions.manifest(tagModel.sourceTag);
    return accepted;
  }

  public static File withoutUi(Encoding encoding, Score score, Tag sourceTag) {
    LilypondParam exportOptions = new LilypondParam();
    // if (encoding.usesExportOptions())
    // exportOptions.load(sourceTag);
    // ScoreIO.write(encoding, null, null, score, exportOptions)
    try {
      return ScoreIO.write(encoding, getFormatFile(encoding, "").toPath(), sourceTag.title, score, exportOptions).toFile();
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    return null;
  }
  // TODO TPF extract to specialized class
  // public static void lilypond1280x720(TagModel tagModel, int global_staff_size) {
  // // final Encoding encoding = Encoding.LILYPOND_PDF;
  // LilypondParam exportOptions = new LilypondParam(tagModel.myScore);
  // boolean accepted = true;
  // // if (encoding.usesExportOptions()) {
  // // // exportOptions.load(tagModel.sourceTag);
  // // ExportOptionsDialog exportOptionsDialog = new ExportOptionsDialog( //
  // // exportOptions, //
  // // ExportParam.getRelevant(tagModel.myScore, encoding.getExportParams()), //
  // // tagModel.sourceTag.toString());
  // // accepted &= exportOptionsDialog.accepted;
  // // // if (accepted)
  // // // exportOptions.manifest(tagModel.sourceTag);
  // // }
  // if (accepted)
  // try {
  // File file = getImageFile(tagModel.sourceTag.title);
  // file.mkdir();
  // File lyFile = new File(file, tagModel.sourceTag.title + ".ly");
  // LilypondHeader lilypondHeader = new LilypondHeader();
  // lilypondHeader.global_staff_size = global_staff_size;
  // lilypondHeader.copyright = true;
  // lilypondHeader.paper.addAll(LilypondConstants.noMargins);
  // {
  // Score score = tagModel.myScore;
  // LilypondWriter lilypondWriter = new LilypondWriter(lilypondHeader);
  // LilypondScore lilypondScore = new LilypondScore(score, exportOptions);
  // lilypondWriter.tocItem(score);
  // lilypondWriter.append(lilypondScore);
  // try (Writer myWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
  // myWriter.write(lilypondWriter.getString());
  // }
  // }
  // // ---
  // Lilypond lilypond = new Lilypond(lyFile);
  // // myLilypond.preview = true;
  // lilypond.png = true;
  // lilypond.setResolutionFor1280x720();
  // // myLilypond.setResolutionFor720x1280();
  // lilypond.compile(GlobalSwitch.GLOBAL.lilypond.toString());
  // for (File myOut : lilypond.getFiles()) {
  // Filename filename = new Filename(myOut);
  // if (filename.hasExtension("png"))
  // try {
  // BufferedImage bufferedImage = ImageConvert.apply(ImageIO.read(myOut), ImageConvert.makeWhiteTransparent(.5));
  // ImageExport.of(filename.withExtension("alpha.png"), bufferedImage);
  // } catch (Exception exception) {
  // exception.printStackTrace();
  // }
  // }
  // GlobalSwitch.navigateTo(lyFile);
  // } catch (Exception exception) {
  // exception.printStackTrace();
  // }
  // }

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
    MidiSequence midiSequence = scoreModel.audioModel.getSequence(scoreModel.myScore, audioConfiguration, PostponedSequence::new);
    File file = new File(dir, title + ".mid");
    try {
      Sequence sequence = midiSequence.getSequence();
      Midi.write(sequence, file.toPath());
      MidiListings.defaultExportHtml(file.toPath());
      List<ProcessBuilder> list = new LinkedList<>();
      list.add(new Pianoteq().midi2wav(file, PianoteqPreset.getInstance(), folder));
      list.add(new LameBatch().getProcessBuilder(LameBatch.quality_default, folder, scoreModel.myScore));
      ProcessManager processManager = new ProcessManager(list);
      processManager.executeSafeWaitFor(file.toPath());
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    GlobalSwitch.open(dir);
  }

  public static void midis(ScoreModel scoreModel, String folder, String title) {
    File dir = getFormatFile(Encoding.MIDI, folder);
    dir.mkdir();
    Map<String, BiFunction<Score, List<Voice>, MidiSequence>> biFunctions = new TreeMap<>();
    biFunctions.put("postponed", PostponedSequence::new);
    biFunctions.put("realtime", RealtimeSequence::new);
    biFunctions.put("voiced", VoicedSequence::new);
    for (Entry<String, BiFunction<Score, List<Voice>, MidiSequence>> entry : biFunctions.entrySet()) {
      AudioConfiguration audioConfiguration = scoreModel.audioModel.getAudioConfiguration(scoreModel.myScore.voices);
      MidiSequence midiSequence = scoreModel.audioModel.getSequence(scoreModel.myScore, audioConfiguration, entry.getValue());
      try {
        File file = new File(dir, title + "_" + entry.getKey() + ".mid");
        Sequence sequence = midiSequence.getSequence();
        Midi.write(sequence, file.toPath());
        MidiListings.defaultExportHtml(file.toPath());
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

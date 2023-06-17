// code by jph
package tpf.dat;

import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BiFunction;

import javax.imageio.ImageIO;
import javax.sound.midi.Sequence;

import sys.Filename;
import sys.ProcessManager;
import sys.col.ImageConvert;
import tpf.GlobalSwitch;
import tpf.Local;
import tpf.enc.Encoding;
import tpf.enc.ExportOptions;
import tpf.enc.ExportParam;
import tpf.enc.MidiFormat;
import tpf.enc.adv.LilypondConstants;
import tpf.enc.adv.LilypondHeader;
import tpf.enc.adv.LilypondScore;
import tpf.enc.adv.LilypondWriter;
import tpf.eng.mod.AudioConfiguration;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;
import tpf.gui.dat.ExportOptionsDialog;
import tpf.mid.seq.MidiListings;
import tpf.mid.seq.MidiSequence;
import tpf.mid.seq.PostponedSequence;
import tpf.mid.seq.RealtimeSequence;
import tpf.mid.seq.VoicedSequence;
import tpf.mid.vst.PianoteqPreset;
import tpf.utl.ExploreExternal;
import tpf.utl.ext.LameBatch;
import tpf.utl.ext.Lilypond;
import tpf.utl.ext.Pianoteq;

// TODO TPF this class does too much
public enum Exports {
  ;
  public static void withUi(Encoding encoding, TagModel tagModel) {
    // ExportOptions myExportOptions = ExportOptions.natural(myTagModel.myScore);
    boolean accepted = true;
    if (encoding.usesExportOptions()) {
      // myExportOptions.load(myTagModel.mySourceTag);
      Set<ExportParam> set = ExportParam.getRelevant(tagModel.myScore, encoding.getExportParams());
      accepted &= showExportOptionsDialog(set, tagModel);
    }
    if (accepted) {
      File file = withoutUi(encoding, tagModel.myScore, tagModel.sourceTag);
      ExploreExternal.navigateTo(file);
    }
  }

  public static boolean showExportOptionsDialog(Set<ExportParam> set, TagModel tagModel) {
    ExportOptions exportOptions = ExportOptions.natural(tagModel.myScore);
    exportOptions.load(tagModel.sourceTag);
    ExportOptionsDialog exportOptionsDialog = new ExportOptionsDialog(exportOptions, set, tagModel.sourceTag.toString());
    boolean accepted = exportOptionsDialog.accepted;
    if (accepted)
      exportOptions.manifest(tagModel.sourceTag);
    return accepted;
  }

  public static File withoutUi(Encoding encoding, Score score, Tag sourceTag) {
    ExportOptions exportOptions = ExportOptions.natural(score);
    if (encoding.usesExportOptions())
      exportOptions.load(sourceTag);
    try {
      return encoding.putScore(getFormatFile(encoding, ""), sourceTag.title, score, exportOptions);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    return null;
  }

  // TODO TPF extract to specialized class
  public static void lilypond1280x720(TagModel tagModel, int global_staff_size) {
    final Encoding encoding = Encoding.LILYPOND;
    ExportOptions exportOptions = ExportOptions.natural(tagModel.myScore);
    boolean accepted = true;
    if (encoding.usesExportOptions()) {
      exportOptions.load(tagModel.sourceTag);
      ExportOptionsDialog exportOptionsDialog = new ExportOptionsDialog( //
          exportOptions, //
          ExportParam.getRelevant(tagModel.myScore, encoding.getExportParams()), //
          tagModel.sourceTag.toString());
      accepted &= exportOptionsDialog.accepted;
      if (accepted)
        exportOptions.manifest(tagModel.sourceTag);
    }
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
        lilypond.compile();
        for (File myOut : lilypond.getFiles()) {
          Filename filename = new Filename(myOut);
          if (filename.hasExtension("png"))
            try {
              BufferedImage bufferedImage = ImageConvert.apply(ImageIO.read(myOut), ImageConvert.makeWhiteTransparent(.5));
              ImageIO.write(bufferedImage, "PNG", filename.withExtension("alpha.png"));
            } catch (Exception myException) {
              myException.printStackTrace();
            }
        }
        ExploreExternal.navigateTo(lyFile);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
  }

  public static File getFormatFile(Encoding encoding, String string) {
    return new File(Local.getInstance().getExportBranch(encoding.toString()), string);
  }

  public static File getImageFile(String string) {
    return new File(Local.getInstance().getExportBranch("images"), string);
  }

  public static void pianoteq(ScoreModel scoreModel, String folder, String title) {
    File dir = getFormatFile(Encoding.MIDI, folder);
    dir.mkdir();
    AudioConfiguration audioConfiguration = scoreModel.audioModel.getAudioConfiguration(scoreModel.myScore.voices);
    MidiSequence midiSequence = scoreModel.audioModel.getSequence(audioConfiguration, PostponedSequence::create);
    File file = new File(dir, title + ".mid");
    try {
      Sequence sequence = MidiSequence.createFrom(midiSequence);
      MidiFormat.write(sequence, file);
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
        MidiFormat.write(sequence, file);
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

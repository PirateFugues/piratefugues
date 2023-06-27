// code by jph
package tpf.enc;

import java.io.File;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import eng.Clef;
import eng.Voice;
import eng.scr.Score;
import sys.mat.IntRange;
import sys.mat.TokenStream;
import tmp.Manager;
import tpf.dat.Tag;
import tpf.eng.mod.TagModel;

@ReflectionMarker
public class ExportOptions {
  private static final String separator = " | ";
  // ---
  public final String partition_default;
  public final String partition_clefs;
  public final String partition_channels;
  public final String partition_separate;
  // ---
  public String partition; // ly
  public Boolean partial = false; // ly
  public Boolean color = false; // ly
  public Boolean index = false; // ly
  public Boolean chord = false; // ly xml
  public Boolean lyric = false; // ly xml midi
  public final boolean text = true; // TODO TPF not sure how this can be properly exported to: ly xml midi

  /** @param score may be null, to specify options in general */
  public ExportOptions(Score score) {
    // TODO TPF API bad
    partition = partition_default = score == null ? null : getStaffPartition(score);
    partition_clefs = score == null ? null : getClefPartition(score);
    partition_channels = score == null ? null : getChannelPartition(score);
    partition_separate = score == null ? null : getVoicePartition(score);
  }

  public static ExportOptions natural(Score score) {
    ExportOptions exportOptions = new ExportOptions(score);
    exportOptions.partial = true;
    exportOptions.color = true;
    exportOptions.chord = true;
    exportOptions.lyric = true;
    return exportOptions;
  }

  private static Manager getManager(Tag tag) {
    return new Manager(new File(TagModel.getTagDirectory(tag), ExportOptions.class.getSimpleName() + ".properties"));
  }

  public void load(Tag tag) {
    Manager manager = getManager(tag);
    partition = manager.getString("partition", partition_default);
    partial = manager.getBoolean("partial", partial);
    color = manager.getBoolean("color", color);
    index = manager.getBoolean("index", index);
    chord = manager.getBoolean("chord", chord);
    lyric = manager.getBoolean("lyric", lyric);
  }

  public void manifest(Tag tag) {
    if (Objects.nonNull(tag)) {
      Manager manager = getManager(tag);
      manager.clear();
      manager.setProperty("partition", partition);
      manager.setProperty("partial", "" + partial);
      manager.setProperty("color", "" + color);
      manager.setProperty("index", "" + index);
      manager.setProperty("chord", "" + chord);
      manager.setProperty("lyric", "" + lyric);
      manager.manifest();
    }
  }

  private List<List<Integer>> getPartitionFrom() {
    List<List<Integer>> list = new LinkedList<>();
    for (String split : partition.split("\\|"))
      list.add(TokenStream.of(split).map(Integer::parseInt).collect(Collectors.toList()));
    return list;
  }

  public List<List<Voice>> getStaffList(Score score) { // ly
    List<List<Voice>> staffList = new LinkedList<>();
    for (List<Integer> list : getPartitionFrom())
      staffList.add(list.stream() //
          .filter(voice -> 0 <= voice && voice < score.voices()) //
          .map(voice -> score.voices.get(voice)) //
          .collect(Collectors.toList()));
    return staffList;
  }

  // ===
  private static String getVoicePartition(Score score) {
    String myString = "";
    for (int voice : IntRange.positive(score.voices()))
      myString += voice + separator;
    if (myString.endsWith(separator))
      myString = myString.substring(0, myString.length() - separator.length());
    return myString;
  }

  private static String getClefPartition(Score myScore) {
    String myString = "";
    Clef prev_clef = Clef.TREBLE;
    String myCollection = "";
    int voice = 0;
    for (Voice myVoice : myScore.voices) {
      if (prev_clef != myVoice.clef) {
        if (!myCollection.isEmpty()) {
          myString += myCollection.trim() + separator;
          myCollection = "";
        }
        prev_clef = myVoice.clef;
      }
      myCollection += " " + voice;
      ++voice;
    }
    myString += myCollection.trim();
    return myString.trim();
  }

  private static String getChannelPartition(Score myScore) {
    String myString = "";
    int prev_channel = 0;
    String myCollection = "";
    int voice = 0;
    for (Voice myVoice : myScore.voices) {
      if (prev_channel != myVoice.channel) {
        if (!myCollection.isEmpty()) {
          myString += myCollection.trim() + separator;
          myCollection = "";
        }
        prev_channel = myVoice.channel;
      }
      myCollection += " " + voice;
      ++voice;
    }
    myString += myCollection.trim();
    return myString.trim();
  }

  private static String getStaffPartition(Score myScore) {
    String myString = "";
    int prev_channel = 0;
    Clef prev_clef = Clef.TREBLE;
    String myCollection = "";
    int voice = 0;
    for (Voice myVoice : myScore.voices) {
      if (prev_channel != myVoice.channel || prev_clef != myVoice.clef) {
        if (!myCollection.isEmpty()) {
          myString += myCollection.trim() + separator;
          myCollection = "";
        }
        prev_channel = myVoice.channel;
        prev_clef = myVoice.clef;
      }
      myCollection += " " + voice;
      ++voice;
    }
    myString += myCollection.trim();
    return myString.trim();
  }
}

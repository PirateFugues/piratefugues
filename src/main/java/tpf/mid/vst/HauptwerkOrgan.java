// code by jph
package tpf.mid.vst;

import java.io.File;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import javax.swing.ImageIcon;

import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.mid.MidiLive;
import ch.alpine.sonata.tri.cho.BalancedChordScore;
import ch.alpine.sonata.tri.cho.ChordScore;
import ch.alpine.tensor.ext.PathName;
import sys.dat.Manager;
import tpf.cfg.TpfLocal;

/** The Pedal division is used to play the bass parts and has the deepest sounds.
 * The Great (bottom manual or second manual from the bottom) division has the main and loudest organ sounds
 * (the diapason chorus or principal chorus).
 * The Swell (second or third manual from the bottom) division has more orchestral and imitative sounds,
 * such as oboes, clarinets and varieties of string-like sounds.
 * Its tone is usually controlled by a swell pedal, which operates shutters on a box that encloses its pipes,
 * allowing the sound volume and brightness to be increased or decreased.
 * The fourth division usually found is the Choir,
 * with its manual positioned below the Great manual.
 * It contains softer, plainer stops for accompanying singers.
 * If there is a fifth division, it is usually the Solo,
 * positioned as the top manual and containing louder, prominent, solo stops. */
public class HauptwerkOrgan extends VirtualStudio {
  /** directory with property files, or null if created in software */
  File directory = null;
  public final Map<Integer, HauptwerkChannel> map = new HashMap<>();
  boolean approved = false;
  String remark = "";

  HauptwerkOrgan(String string, ImageIcon imageIcon) {
    super(string, imageIcon);
  }

  static HauptwerkOrgan fromDirectory(File directory) {
    PathName filename = PathName.of(directory.toPath());
    HauptwerkOrgan hauptwerkOrgan = new HauptwerkOrgan( //
        filename.title(), new ImageIcon(new File(directory, "thumb.png").toString()));
    hauptwerkOrgan.directory = directory;
    hauptwerkOrgan.reload();
    return hauptwerkOrgan;
  }

  private Manager getManagerGeneral() {
    if (directory == null)
      throw new RuntimeException();
    return new Manager(new File(directory, "general.properties").toPath());
  }

  private void reload() {
    if (directory != null) {
      map.clear();
      {
        Manager manager = getManagerGeneral();
        approved = manager.getBoolean("approved", approved);
        nrpn_channel = manager.getInteger("nrpn_channel", nrpn_channel);
        remark = manager.getString("remark", remark);
        // System.out.println(nrpn_channel + " nrpn_channel");
      }
      for (File file : directory.listFiles()) {
        PathName filename = PathName.of(file.toPath());
        if (filename.hasExtension("properties") && filename.title().matches("\\d")) {
          HauptwerkChannel hauptwerkChannel = HauptwerkChannel.fromFile(file);
          int channel = hauptwerkChannel.channel;
          map.put(channel, hauptwerkChannel);
          // cmap[channel] = channel;
        }
      }
      // ---
      isConsistent();
    }
  }

  /** @return maximum channels, not all of which have to have stops */
  int maxChannels() {
    return map.size();
  }

  /** @return number of channels with stops */
  int effectiveChannels() {
    return (int) map.values().stream() //
        .filter(hauptwerkChannel -> !hauptwerkChannel.isEmpty()) //
        .count();
  }

  private void isConsistent() {
    Set<Integer> nrpns = new HashSet<>();
    map.values().stream().flatMap(c -> c.stops.values().stream()).forEach(nrpn -> {
      if (!nrpns.add(nrpn))
        System.out.println("duplicate nrpn " + nrpn);
    });
  }

  private Stream<Integer> allNrpn() {
    return map.values().stream() //
        .flatMap(hauptwerkChannel -> hauptwerkChannel.stops.values().stream()); //
  }

  @Override
  public void sendAllNrpnOff() {
    allNrpn().forEach(nrpn -> {
      new MidiLive(TpfLocal.INSTANCE.getMidiPut()).sendNrpnAndData(nrpn_channel, nrpn, 0);
      try {
        Thread.sleep(3);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    });
  }

  @Override
  public ChordScore createChordScore() {
    return new BalancedChordScore(0, 1);
  }

  @Override
  public int getDefaultChannel() {
    return channel(1);
  }

  @Override
  public Set<Integer> getNrpnFor(int channel, Dynamic dynamics) {
    if (map.containsKey(channel))
      return map.get(channel).getNrpnFor(dynamics);
    return super.getNrpnFor(channel, dynamics);
  }

  @Override
  public String getShortDescription() {
    StringBuilder stringBuilder = new StringBuilder();
    stringBuilder.append("channels: " + effectiveChannels());
    stringBuilder.append(" stops: "); // + allNrpn().count()
    for (HauptwerkChannel hauptwerkChannel : map.values())
      if (!hauptwerkChannel.isEmpty())
        stringBuilder.append(hauptwerkChannel.stops.size() + "/");
    String string = stringBuilder.toString();
    return string.substring(0, string.length() - 1);
  }

  @Override
  public String getRemark() {
    return remark;
  }

  /** identifies a usable channel: */
  @Override
  public int channel(int channel) {
    if (map.containsKey(channel) && !map.get(channel).isEmpty())
      return channel;
    // ---
    return map.entrySet().stream() //
        .filter(entry -> !entry.getValue().isEmpty()) //
        .map(entry -> entry.getKey()) //
        .findFirst().orElse(channel);
  }

  @Override
  public VirtualStudioEditor createEditor() {
    return new HauptwerkEditor(this);
  }

  @Override
  public void manifest() {
    if (directory != null) {
      {
        Manager manager = getManagerGeneral();
        manager.setProperty("approved", "" + approved);
        manager.setProperty("nrpn_channel", nrpn_channel);
        manager.setProperty("remark", remark);
        manager.manifest();
      }
      // ---
      for (HauptwerkChannel hauptwerkChannel : map.values()) {
        File file = new File(directory, hauptwerkChannel.channel + ".properties");
        try (PrintStream printStream = new PrintStream(file)) {
          hauptwerkChannel.writeTo(printStream);
          // System.out.println(myFile);
        } catch (Exception exception) {
          exception.printStackTrace();
        }
      }
    }
  }

  @Override
  boolean isApproved() {
    return approved;
  }
}

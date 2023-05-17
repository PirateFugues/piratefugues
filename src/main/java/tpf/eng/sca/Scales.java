package tpf.eng.sca;

import eng.HeptatonicScale;
import eng.Note;
import eng.Scale;
import tpf.syn.Torrent;

public enum Scales {
  ;
  public static void transposeInstance(Scale scale, Torrent torrent, int delta) {
    torrent.list.forEach(note -> scale.transposeInstance(note, delta));
  }

  public static Torrent transpose(Scale scale, Torrent torrent, int delta) { // only called once outside from here
    Torrent myReturn = new Torrent(torrent.attributes);
    for (Note note : torrent)
      myReturn.list.add(scale.transpose(note, delta));
    return myReturn;
  }

  public static Torrent inversion(Scale scale, Torrent torrent, int delta) {
    Torrent myReturn = new Torrent(torrent.attributes);
    for (Note note : torrent)
      myReturn.list.add(new Note(scale.getToneFromIndex(delta - scale.indexOf(note.getTone().pitch)), note.getTicks()));
    return myReturn;
  }

  public static Torrent projectTorrent(HeptatonicScale heptatonicScale, Torrent myTorrent) {
    Torrent myReturn = new Torrent(myTorrent.attributes);
    myTorrent.list.stream() //
        .map(heptatonicScale::projectNote) //
        .forEach(myReturn.list::add); // since return.list is already instantiated
    return myReturn;
  }
}

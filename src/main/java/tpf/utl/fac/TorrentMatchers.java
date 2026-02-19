// code by jph
package tpf.utl.fac;

import java.util.function.BiFunction;

import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.scr.TorrentEncoder;
import tpf.prj.mat.ItemMatcher;

public enum TorrentMatchers {
  /** ivory delta */
  ivory((myScore, myTorrent) -> new TorrentMatcher(myScore, myTorrent) {
    @Override
    protected String encode(Score myScore, Torrent myTorrent) {
      return TorrentEncoder.encodeIvoryDelta(myTorrent, false, false);
    }

    @Override
    protected String getDescription() {
      return "relative";
    }
  }, "lenient melody matching"), //
  /** ... */
  pitch((myScore, myTorrent) -> new TorrentMatcher(myScore, myTorrent) {
    @Override
    protected String encode(Score myScore, Torrent myTorrent) {
      return TorrentEncoder.encodeNatur_PitchDelta(myScore.keySignature.tonic(), myTorrent);
    }

    @Override
    protected String getDescription() {
      return "chromatic";
    }
  }, "find chromatic sequences, e.g. Lamento Bass"), //
  /** to find B-A-C-H */
  tones((myScore, myTorrent) -> new TorrentMatcher(myScore, myTorrent) {
    @Override
    protected String encode(Score myScore, Torrent myTorrent) {
      return TorrentEncoder.encodeToneMod12(myTorrent);
    }

    @Override
    protected String getDescription() {
      return "tone mod12";
    }
  }, "find literals, e.g. B-A-C-H"), //
  ;

  private final BiFunction<Score, Torrent, ItemMatcher> myBiFunction;
  public final String myToolTip;

  private TorrentMatchers(BiFunction<Score, Torrent, ItemMatcher> myFactory, String myToolTip) {
    this.myBiFunction = myFactory;
    this.myToolTip = myToolTip;
  }

  public ItemMatcher getMatcher(Score myScore, Torrent myTorrent) {
    return myBiFunction.apply(myScore, myTorrent);
  }
}

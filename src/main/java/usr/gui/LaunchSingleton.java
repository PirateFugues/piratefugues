// code by jph
package usr.gui;

import java.io.IOException;

import tpf.HcSvntDracones;
import tpf.Local;
import tpf.dat.Tag;

enum LaunchSingleton {
  ;
  static void fireUp() throws IOException {
    Local.getInstance();
    // DesignThemeBuilder.manifestAll();
    // MidiLocal.getInstance().configure();
    // sch0483p bwv0442 bwv0791 bwv0849_1 bwv0719b prc39_3motif bwv1051_02 prc39_3m prc39_3motif chordtest audiomodel scoremotif
    // bwv0874_2inlay bwv0893_1_seqtest extreme
    // chordtest
    // bwv1012_3 bwv0893_1_seqtest clefbounds tower_test prc39_3
    Tag myTag = Tag.findByTitle("bwv0439"); // tower_test3 tow0442m bwv0487 hepta_test bwv0451 acciaccatura fonttest bwv0874_2inlay sch0500_test bwv0601
                                            // fonttest sia3_51 tow0466 bwv0874_2inlay
    HcSvntDracones.launchSingleton(myTag); // bwv0639press bwv0988_05shake men35_2a bwv0604 bwv606 mm_PF_01 prc39_3 sia229 bwv0874_2
    // HcSvntDracones.launchSingleton(myTag);
  }

  public static void main(String[] args) throws Exception {
    fireUp();
  }
}

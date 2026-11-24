// code by jph
package tpf.gui.col;

import java.awt.Color;
import java.util.EnumSet;
import java.util.Set;

import ch.alpine.bridge.col.HuePalette;

/** first elements are delivered with priority */
public enum ShapeType {
  INLAY_SIZE, // InlayBuffer; in headerRow
  TANGENTS_ARROW, // Transit; in headerRow
  TANGENTS_POINT, // Transit; in headerRow
  TRACKING_POINT, // TrackingCurve; in headerRow
  TORRENT_HOOK, // Torrent; in headerRow
  CONDITION, // in string row
  INSTRUCTION, // stack header row
  // ---
  ORNAMENT, // Ornament
  DYNAMICS, // Dynamics
  LYRIC, // Lyric, and text
  FUGALSEED, //
  // ---
  TONE_NOT_IMPLIED, //
  NOTE, // Note
  NOTE_SINGLE, // Note
  MOTIF_TORRENT, // Torrent
  INLAY_ATTRIBUTES, // Attributes
  // ---
  FIGUREDBASS, // FiguredBass
  CHORD, // ChordCoverage and ChordFilter
  DIATONE_STRING, //
  // ---
  NUMBER, // NumberRow
  // ---
  PLAY_START; // SelectionRow

  public static final Set<ShapeType> hover = EnumSet.of( //
      INLAY_SIZE, TANGENTS_ARROW, TANGENTS_POINT, TRACKING_POINT, TORRENT_HOOK, CONDITION, INSTRUCTION, //
      ORNAMENT, DYNAMICS, LYRIC, //
      FUGALSEED, //
      NOTE, // OUTSIDE_SCALE
      FIGUREDBASS, //
      CHORD, DIATONE_STRING, //
      NUMBER, //
      PLAY_START);

  public Color getColor(double s, double v, double a) {
    return HuePalette.LUMA.getColor(ordinal(), s, v, a);
  }
}

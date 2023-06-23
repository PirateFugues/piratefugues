// code by jph
package tpf.enc.adv;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.sca.Round;
import sys.mat.IntRange;

public class LilypondConstants {
  // ---
  /** use 16,18 for more notes per page... default seems 20 */
  public static final int default_global_staff_size = 20;
  public static final String default_paper_size = "a4";
  // ---
  public static final List<String> noMargins = Arrays.asList( //
      "top-margin = 0\\mm", //
      "bottom-margin = 0\\mm", //
      "left-margin = 2\\mm", // for piano staff symbol '{'
      "right-margin = 0\\mm" //
  );

  public static final List<String> topBottomMargins(int top, int bottom) {
    return Arrays.asList( //
        "top-margin = " + top + "\\mm", //
        "bottom-margin = " + bottom + "\\mm" //
    );
  }

  public static final List<String> twoSidedBook(int inner, int outer) {
    return Arrays.asList( //
        "two-sided = ##t", //
        "inner-margin = " + inner + "\\mm", //
        "outer-margin = " + outer + "\\mm"); //
  }

  /** The level of indentation for the first system in a score. */
  public static final String indentZero = "indent = 0\\mm";
  /** If set to true, systems will not spread vertically down the page.
   * This does not affect the last page.
   * This should be set to true for pieces that have
   * only two or three systems per page, for example orchestral scores. */
  public static final String ragged_bottom = "ragged-bottom = ##t";
  /** additional info for debugging */
  public static final String annotate_spacing = "annotate-spacing = ##t";
  /** toc with dots */
  public static final String tocItemWithDotsMarkup = "tocItemMarkup = \\tocItemWithDotsMarkup";

  public static String system_system_spacing_padding(int i) {
    return "system-system-spacing.padding = #" + i;
  }

  static String rgbColor(Color color) {
    float[] myFloat = color.getRGBComponents(new float[4]);
    StringBuilder stringBuilder = new StringBuilder("#(rgb-color");
    for (int c0 : IntRange.positive(3)) {
      stringBuilder.append(" ");
      stringBuilder.append(Round._3.apply(RealScalar.of(myFloat[c0])));
    }
    stringBuilder.append(")");
    return stringBuilder.toString();
  }

  static String inQuotes(String string) {
    return '\"' + string.replace("\"", "''") + '\"';
  }

  static String asMarkup(boolean fillLine, String prefix, String string) {
    StringBuilder stringBuilder = new StringBuilder();
    stringBuilder.append("\\markup ");
    if (fillLine)
      stringBuilder.append("\\fill-line ");
    stringBuilder.append("{ ");
    if (Objects.nonNull(prefix) && !prefix.isEmpty())
      stringBuilder.append(prefix + " ");
    stringBuilder.append(inQuotes(string));
    stringBuilder.append("}");
    // \markup \with-color #white { ... }
    return stringBuilder.toString();
  }

  public static String layoutStaff(int size) {
    return "#(layout-set-staff-size " + size + ")";
  }
}

// code by jph
package sys.svg;

public class SvgGlyph {
  /** typically consists of 1 char, i.e. string.length() == 1 */
  public final String string;
  /** drawing instructions; for quick glyph comparison */
  public final String d;

  public SvgGlyph(String string, String d) {
    this.string = string;
    this.d = d;
  }

  @Override
  public String toString() {
    return string;
  }

  /** @return in lower-case */
  public String toUnicodeHex() {
    StringBuilder stringBuilder = new StringBuilder();
    for (char chr : string.toCharArray())
      stringBuilder.append(String.format("%04x", (int) chr));
    return stringBuilder.toString();
  }

  public String d() {
    return d;
  }
}

// code by jph
package sys.mat;

public enum FriendlyFormat {
  ;
  /** by aioobe on stackoverflow
   * 
   * @param bytes
   * @param si
   * @return */
  public static String byteSize(long bytes, boolean si) {
    int unit = si ? 1000 : 1024;
    if (bytes < unit)
      return bytes + " B";
    int exp = (int) (Math.log(bytes) / Math.log(unit));
    String pre = (si ? "kMGTPE" : "KMGTPE").charAt(exp - 1) + (si ? "" : "i");
    return String.format("%.1f %sB", bytes / Math.pow(unit, exp), pre);
  }

  public static String chop(int decimals, double value) {
    String myString = String.format("%1." + decimals + "f", value);
    int index = myString.indexOf('.');
    if (0 < index) {
      char[] myChar = myString.toCharArray();
      int count;
      for (count = myString.length() - 1; index < count; --count) {
        if (myChar[count] != '0')
          break;
      }
      if (count == index)
        --count;
      myString = myString.substring(0, count + 1);
    }
    return myString;
  }
}

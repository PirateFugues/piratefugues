// code by jph
package sys;

import java.util.Calendar;

public enum SpecialDate {
  ;
  public static boolean isChristmas() {
    Calendar calendar = Calendar.getInstance();
    int month = calendar.get(Calendar.MONTH); // 0 is January
    int day = calendar.get(Calendar.DAY_OF_MONTH);
    return month == 11 && 6 <= day;
  }
}

package snf;

import java.util.stream.Collectors;
import java.util.stream.Stream;

enum StaticHelper {
  ;
  public static String toCamelCase(String string) {
    return Stream.of(string.split("_")) //
        .map(StaticHelper::headRest) //
        .collect(Collectors.joining());
  }

  private static String headRest(String string) {
    return string.substring(0, 1) + string.substring(1).toLowerCase();
  }
}

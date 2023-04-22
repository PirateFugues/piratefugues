// code by jph
package tpf.prj.mat;

@Deprecated
enum EnumUtils {
  ;
  /** for example:
   * fromString(Natur.class, "a")
   * 
   * @param cls
   * @param string
   * @return */
  public static <T extends Enum<T>> T fromString(Class<T> cls, String string) {
    for (T type : cls.getEnumConstants())
      if (type.toString().equalsIgnoreCase(string))
        return type;
    return null;
  }
}

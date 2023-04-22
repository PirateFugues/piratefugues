// code by jph
package sys.dat;

import java.util.Objects;

public class UniqueValue<T> {
  public static <T> UniqueValue<T> of(T value) {
    UniqueValue<T> uniqueValue = new UniqueValue<>();
    try {
      uniqueValue.set(value);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    return uniqueValue;
  }

  private T value = null;

  public void set(T value) throws Exception {
    if (Objects.isNull(this.value))
      this.value = value;
    else //
    if (!this.value.equals(value))
      throw new Exception("attempt to change value from " + this.value + " to " + value);
  }

  public T get() {
    return value;
  }

  /** @return true if there is a value present, otherwise false. */
  public boolean isPresent() { // name from Optional
    return Objects.nonNull(value);
  }

  /** @param value
   * @return the value if present, otherwise return myValue. */
  public T orElse(T value) { // name from Optional
    return isPresent() ? this.value : value;
  }
}

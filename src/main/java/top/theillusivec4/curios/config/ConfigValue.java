package top.theillusivec4.curios.config;

public final class ConfigValue<T> {

  private T value;

  public ConfigValue(T value) {
    this.value = value;
  }

  public T get() {
    return this.value;
  }

  public void set(T value) {
    this.value = value;
  }
}

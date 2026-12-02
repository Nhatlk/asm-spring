package com.edu.selenium.base;

import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

public final class ConfigurationReader {

  private static final Properties properties = new Properties();

  private ConfigurationReader() {
  }

  static {
    try (InputStream input = ConfigurationReader.class
        .getClassLoader()
        .getResourceAsStream("config.properties")) {

      if (input == null) {
        throw new IllegalStateException(
            "Không tìm thấy config.properties");
      }

      properties.load(input);

    } catch (IOException e) {
      throw new IllegalStateException(
          "Không thể đọc file cấu hình", e);
    }
  }

  public static String getProperty(String key) {

    String value = System.getProperty(key);

    if (value == null) {
      value = properties.getProperty(key);
    }

    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(
          "Thiếu cấu hình: " + key);
    }

    return value.trim();
  }

  public static int getInt(String key) {
    return Integer.parseInt(getProperty(key));
  }
}

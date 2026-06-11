package com.example.demo.utils;

public class CsvUtils {

  public static String escape(String value) {

    if (value == null) {
      return "";
    }

    String escaped = value.replace("\"", "\"\"");

    if (escaped.contains(",")
        || escaped.contains("\"")
        || escaped.contains("\n")
        || escaped.contains("\r")) {

      return "\"" + escaped + "\"";
    }

    return escaped;
  }
}
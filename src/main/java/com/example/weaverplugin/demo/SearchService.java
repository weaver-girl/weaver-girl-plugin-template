package com.example.weaverplugin.demo;

/**
 * Stand-in for a class whose input a plugin records and whose output it sanitises.
 *
 * <p>Used by the taint example: {@link #toSql(String)} is a sink, {@link #sanitize(String)} is the
 * escape/validator whose result the plugin marks safe.
 */
public class SearchService {

  /** A "sink": the argument reaches something dangerous. */
  public String toSql(String filter) {
    return "SELECT * FROM items WHERE name = '" + filter + "'";
  }

  /** A sanitiser: its return value is safe even when the input was tainted. */
  public String sanitize(String value) {
    return value.replace("'", "''");
  }
}

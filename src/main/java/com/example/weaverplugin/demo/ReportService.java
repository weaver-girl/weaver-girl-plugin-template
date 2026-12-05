package com.example.weaverplugin.demo;

/**
 * Stand-in for a class whose construction is observable.
 *
 * <p>A constructor hook cannot be expressed through {@code AbstractPlugin}'s fluent builder, which
 * selects methods by name; it needs a raw {@code InterceptorDefinition} with {@link
 * com.github.cc11001100.weavergirl.api.matcher.MethodMatcher#byConstructor(String)}. This class
 * gives that example a target.
 *
 * <p>See {@code docs/03-interceptors.md#constructors} for the engine limits the hook inherits
 * ({@code skipMethod()}/{@code onException()} are not honoured).
 */
public class ReportService {

  private final String title;

  /** Constructor hook target: arguments are visible, the allocation cannot be cancelled. */
  public ReportService(String title) {
    this.title = title;
  }

  public String title() {
    return title;
  }
}

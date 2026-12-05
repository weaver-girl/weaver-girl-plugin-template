package com.example.weaverplugin.demo;

/**
 * Stand-in for the application class a plugin instruments.
 *
 * <p>It is deliberately ordinary: nothing here references Weaver-Girl. The plugin that instruments
 * it is loaded by the agent from a jar, and the application never knows it exists.
 *
 * <p>Each member exercises one shape a template reader needs to see:
 *
 * <ul>
 *   <li>{@link #placeOrder(String)} — a normal call with an argument and a return value.
 *   <li>{@link #preview(String)} — a call a plugin may short-circuit before the body runs.
 *   <li>{@link #cancelOrder(String)} — a call that throws, for the exception and catch hooks.
 *   <li>{@link #getOwner()} / {@link #setOwner(String)} — a field accessor pair for field hooks.
 *       The names must follow the {@code getX}/{@code isX}/{@code setX} convention: the field advice
 *       derives the field from the accessor name, and a method that does not follow it is invisible
 *       to a field hook.
 * </ul>
 */
public class OrderService {

  /** Field targeted by the field-hook example. No plugin references it directly. */
  private String owner = "alice";

  /** A normal call whose argument, return value and duration are all observable. */
  public String placeOrder(String orderId) {
    return "confirmed:" + orderId;
  }

  /** A call whose body can be skipped by a before/around hook that supplies its own answer. */
  public String preview(String orderId) {
    return "preview:" + orderId;
  }

  /** A call that fails. The exception hook sees the throwable; the catch hook may swallow it. */
  public String cancelOrder(String orderId) {
    throw new IllegalStateException("order " + orderId + " is already shipped");
  }

  /**
   * A call that fails and is not caught by the catch example (it throws a different exception type),
   * so the circuit-breaker example can observe the failure and decide.
   */
  public String refundOrder(String orderId) {
    throw new UnsupportedOperationException("refund refused for " + orderId);
  }

  /** Field read accessor — the only shape a field hook can see for a raw field. */
  public String getOwner() {
    return owner;
  }

  /** Field write accessor. A field hook may replace the value or reject the write. */
  public void setOwner(String owner) {
    this.owner = owner;
  }
}

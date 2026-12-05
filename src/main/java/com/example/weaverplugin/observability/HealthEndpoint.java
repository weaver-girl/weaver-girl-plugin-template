package com.example.weaverplugin.observability;

import com.github.cc11001100.weavergirl.api.http.EndpointBinding;
import com.github.cc11001100.weavergirl.api.observability.HealthChecks;
import com.github.cc11001100.weavergirl.api.observability.HealthReport;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * Exposes the agent's health report and the plugin's own counters over HTTP.
 *
 * <p>The endpoint is built with {@link EndpointBinding}, which applies the agent's own safe defaults:
 * bind to loopback unless told otherwise, cap the worker threads, and enforce a bearer token when one
 * is configured. A plugin that exposes data should not open a bare {@code HttpServer}: an
 * unauthenticated endpoint on a public interface is a governance hole.
 *
 * <p>The server is started in {@link #start()} (called from the plugin's {@code init}, once the
 * plugin is active) and stopped in {@link #stop()} (called from {@code destroy}).
 */
public final class HealthEndpoint {

  private final String bindAddress;
  private final int port;
  private final int maxThreads;
  private final String authToken;

  private HttpServer server;

  public HealthEndpoint(String bindAddress, int port, int maxThreads, String authToken) {
    this.bindAddress = bindAddress;
    this.port = port;
    this.maxThreads = maxThreads;
    this.authToken = authToken;
  }

  /** Build and start the server. Idempotent. */
  public synchronized HealthEndpoint start() throws IOException {
    if (server != null) {
      return this;
    }
    server =
        EndpointBinding.create(
            EndpointBinding.address(bindAddress), port, EndpointBinding.maxThreads("" + maxThreads));
    server.createContext(
        "/demo/health", EndpointBinding.authenticate(new HealthHandler(), authToken));
    server.createContext(
        "/demo/report", EndpointBinding.authenticate(new ReportHandler(), authToken));
    server.start();
    return this;
  }

  /** Stop the server; safe when never started. */
  public synchronized void stop() {
    if (server != null) {
      server.stop(0);
      server = null;
    }
  }

  /** The bound port, or -1 before the server starts. */
  public synchronized int boundPort() {
    if (server == null) {
      return -1;
    }
    InetSocketAddress address = server.getAddress();
    return address == null ? -1 : address.getPort();
  }

  /** The health report of every check the agent has. */
  private static final class HealthHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
      HealthReport report = HealthChecks.checkAll();
      String body =
          "{\"overall\":\""
              + report.getOverallStatus()
              + "\",\"components\":"
              + report.getComponentCount()
              + "}";
      write(exchange, 200, body);
    }
  }

  /** A small JSON body a diagnostics page could read. */
  private static final class ReportHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
      write(exchange, 200, "{\"demo\":\"weaver-girl-plugin-template\"}");
    }
  }

  private static void write(HttpExchange exchange, int status, String body) throws IOException {
    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().add("Content-Type", "application/json");
    exchange.sendResponseHeaders(status, bytes.length);
    OutputStream out = exchange.getResponseBody();
    try {
      out.write(bytes);
    } finally {
      exchange.close();
    }
  }
}

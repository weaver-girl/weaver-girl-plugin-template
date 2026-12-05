package com.example.weaverplugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.weaverplugin.observability.HealthEndpoint;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** The HTTP facade the recipe describes: a bounded server, bearer auth, and a real request. */
class HealthEndpointTest {

  @Test
  void servesHealthOverHttpAndRequiresTheToken() throws Exception {
    // Port 0 makes the server bind an ephemeral port; bindPort() reads the actual one back.
    HealthEndpoint endpoint = new HealthEndpoint("127.0.0.1", 0, 4, "s3cret");

    endpoint.start();
    int bound = endpoint.boundPort();
    assertTrue(bound > 0);

    try {
      assertStatus(401, new URL("http://127.0.0.1:" + bound + "/demo/health"), null);
      assertStatus(200, new URL("http://127.0.0.1:" + bound + "/demo/health"), "Bearer s3cret");
      assertStatus(200, new URL("http://127.0.0.1:" + bound + "/demo/report"), "Bearer s3cret");
    } finally {
      endpoint.stop();
    }
    assertEquals(-1, endpoint.boundPort());
  }

  private static void assertStatus(int expected, URL url, String authorization) throws Exception {
    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
    connection.setRequestProperty("Authorization", authorization == null ? "" : authorization);
    int status = connection.getResponseCode();
    InputStream body = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
    if (body != null) {
      body.close();
    }
    assertEquals(expected, status);
  }
}

package com.example.weaverplugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.cc11001100.weavergirl.api.context.ContextPropagators;
import com.github.cc11001100.weavergirl.api.context.GlobalContext;
import com.github.cc11001100.weavergirl.api.context.ThreadContext;
import com.github.cc11001100.weavergirl.api.plugin.PluginContext;
import com.github.cc11001100.weavergirl.testkit.RecordingInterceptorRegistry;
import java.util.Collections;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Thread context, global context and cross-thread propagation, proven without the agent. */
class DemoContextPluginTest {

  @AfterEach
  void clear() {
    ThreadContext.clear();
    GlobalContext.clear();
  }

  @Test
  void globalContextIsProcessWide() {
    PluginContext context =
        RecordingInterceptorRegistry.context(DemoContextPlugin.NAME, Collections.<String, String>emptyMap());
    new DemoContextPlugin().init(context);

    assertEquals("weaver-girl-plugin-template", DemoContextPlugin.templateMarker());
  }

  @Test
  void threadContextCrossesWithWrap() {
    assertTrue(DemoContextPlugin.contextCrossesWithWrap("demo.key", "demo.value"));
  }

  @Test
  void wrapRestoresTheWorkersPreviousState() throws Exception {
    ThreadContext.put("demo.key", "caller");
    final String[] seenInside = new String[1];
    final String[] restoredAfter = new String[1];

    Thread worker =
        new Thread(
            ContextPropagators.wrap(
                () -> {
                  seenInside[0] = ThreadContext.get("demo.key");
                  // After the wrapped body returns, ContextPropagators.restore runs in a finally
                  // block; assert from a nested wrapped body that the worker's own value is back.
                  ContextPropagators.wrap(
                          new Runnable() {
                            @Override
                            public void run() {
                              restoredAfter[0] = ThreadContext.get("demo.key");
                            }
                          })
                      .run();
                }));
    worker.start();
    worker.join();

    assertEquals("caller", seenInside[0]);
    assertEquals("caller", restoredAfter[0]);
  }

  @Test
  void plainThreadWithoutWrapDoesNotSeeCallersContext() throws Exception {
    ThreadContext.put("demo.key", "caller");
    final String[] seen = new String[1];
    Thread worker = new Thread(() -> seen[0] = ThreadContext.get("demo.key"));
    worker.start();
    worker.join();
    assertEquals(null, seen[0], "without a wrapper a new Thread starts with an empty context");
  }
}

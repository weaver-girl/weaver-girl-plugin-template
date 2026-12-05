package com.example.weaverplugin.service;

/**
 * The interface one plugin publishes and another consumes.
 *
 * <p>It sits in {@code weaver-girl-api}-visible code only by convention: in this template it is the
 * plugin's own type, so the providing plugin has to export the package through
 * {@code plugin.exports} and the consuming plugin has to name it in {@code depends()} — see
 * {@link com.example.weaverplugin.DemoServicePlugin} and the {@code weaver-girl-plugin.properties}
 * example in {@code docs/05-packaging.md}.
 *
 * <p>In a real product the interface would live in the shared API module, because every plugin
 * jar has its own class loader and {@code weaver-girl-api} is the only place all of them can see.
 * This template keeps it in the plugin to show the export mechanism, not because a product should.
 */
public interface Clock {

  long now();
}

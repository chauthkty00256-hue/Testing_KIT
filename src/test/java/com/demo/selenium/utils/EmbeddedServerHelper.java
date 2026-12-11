package com.demo.selenium.utils;

import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.openqa.selenium.support.ui.FluentWait;

import java.io.File;
import java.net.HttpURLConnection;
import java.net.URI;
import java.time.Duration;

/**
 * Manages the local Embedded Tomcat server for Selenium E2E runs.
 * Reuses an already running AppServer if reachable; otherwise starts one automatically
 * and verifies readiness via FluentWait (no Thread.sleep).
 */
public final class EmbeddedServerHelper {

    private static volatile Tomcat tomcat;
    private static volatile boolean startedByTest = false;
    private static volatile String resolvedBaseUrl;

    private EmbeddedServerHelper() {
    }

    public static synchronized String ensureServerRunning() {
        if (resolvedBaseUrl != null && isEndpointReady(resolvedBaseUrl + "/login")) {
            return resolvedBaseUrl;
        }

        int port = Integer.parseInt(System.getProperty("e2e.port", "8080"));
        String baseUrl = System.getProperty("e2e.baseUrl", "http://localhost:" + port);
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        resolvedBaseUrl = baseUrl;

        if (isEndpointReady(baseUrl + "/login")) {
            return baseUrl;
        }

        startEmbeddedTomcat(port);
        waitUntilReady(baseUrl + "/login");
        return baseUrl;
    }

    private static void startEmbeddedTomcat(int port) {
        try {
            String webappDir = new File("src/main/webapp").getAbsolutePath();
            String classesDir = new File("target/classes").getAbsolutePath();

            Tomcat server = new Tomcat();
            server.setPort(port);
            server.setBaseDir(new File("target/tomcat-test-" + port).getAbsolutePath());
            server.getConnector();

            StandardContext ctx = (StandardContext) server.addWebapp("", webappDir);
            ctx.setParentClassLoader(EmbeddedServerHelper.class.getClassLoader());
            WebResourceRoot resources = new StandardRoot(ctx);
            resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes", classesDir, "/"));
            ctx.setResources(resources);

            server.start();
            tomcat = server;
            startedByTest = true;

            Runtime.getRuntime().addShutdownHook(new Thread(EmbeddedServerHelper::stopIfStartedByTest));
        } catch (Exception e) {
            throw new IllegalStateException("Khong the khoi dong Embedded Tomcat tren cong " + port, e);
        }
    }

    private static void waitUntilReady(String healthUrl) {
        FluentWait<String> wait = new FluentWait<>(healthUrl)
                .withTimeout(Duration.ofSeconds(25))
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(Exception.class);
        Boolean ready = wait.until(EmbeddedServerHelper::isEndpointReady);
        if (!Boolean.TRUE.equals(ready)) {
            throw new IllegalStateException("Server khong san sang tai: " + healthUrl);
        }
    }

    private static boolean isEndpointReady(String urlStr) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) URI.create(urlStr).toURL().openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(1000);
            conn.setReadTimeout(1000);
            int code = conn.getResponseCode();
            return code >= 200 && code < 400;
        } catch (Exception e) {
            return false;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public static synchronized void stopIfStartedByTest() {
        if (startedByTest && tomcat != null) {
            try {
                tomcat.stop();
                tomcat.destroy();
            } catch (Exception ignored) {
            } finally {
                tomcat = null;
                startedByTest = false;
            }
        }
    }
}

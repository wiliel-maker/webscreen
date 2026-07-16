package com.example.client;

import java.io.File;
import me.friwi.jcefmaven.CefAppBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.cef.CefApp;
import org.cef.CefClient;
import org.cef.CefSettings;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.handler.CefDisplayHandlerAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CefBootstrap {
   private static final Logger LOGGER = LoggerFactory.getLogger("webscreen-cef");
   private static final File INSTALL_DIR = FabricLoader.getInstance().getGameDir().resolve("webscreen-jcef").toFile();
   public static final int WIDTH = 1280;
   public static final int HEIGHT = 800;
   public static final String DEFAULT_URL = "https://example.com";
   private static CefApp cefApp;
   private static volatile CefClient cefClient;

   private CefBootstrap() {
   }

   public static void initAsync() {
      Thread thread = new Thread(CefBootstrap::init, "webscreen-cef-init");
      thread.setDaemon(true);
      thread.start();
   }

   private static void init() {
      try {
         LOGGER.info("[webscreen] Инициализирую JCEF внутри Minecraft...");
         CefAppBuilder cefappbuilder = new CefAppBuilder();
         cefappbuilder.setInstallDir(INSTALL_DIR);
         CefSettings cefsettings = cefappbuilder.getCefSettings();
         cefsettings.windowless_rendering_enabled = true;
         // Unique cache path per game instance. Without it, two Minecraft clients on ONE
         // machine share CEF's singleton and the second instance renders nothing (no onPaint).
         File file = FabricLoader.getInstance().getGameDir().resolve("webscreen-cache").toFile();
         file.mkdirs();
         cefsettings.root_cache_path = file.getAbsolutePath();
         cefsettings.cache_path = file.getAbsolutePath();
         cefappbuilder.addJcefArgs("--disable-gpu", "--no-sandbox", "--off-screen-rendering-enabled");
         cefApp = cefappbuilder.build();
         cefClient = cefApp.createClient();
         cefClient.addDisplayHandler(new CefDisplayHandlerAdapter() {
            @Override
            public void onAddressChange(CefBrowser browser, CefFrame frame, String url) {
               if (frame == null || frame.isMain()) {
                  ScreenManager.onAddressChanged(browser, url);
               }
            }
         });
         LOGGER.info("[webscreen] >>> JCEF ЗАПУЩЕН. Версия: {}", cefApp.getVersion());
      } catch (Throwable throwable) {
         LOGGER.error("[webscreen] >>> JCEF init FAILED", throwable);
      }
   }

   public static CefClient client() {
      return cefClient;
   }

   public static void shutdown() {
      try {
         ScreenManager.disposeAll();
         CefClient cefclient = cefClient;
         if (cefclient != null) {
            cefclient.dispose();
            cefClient = null;
         }

         CefApp cefapp = cefApp;
         if (cefapp != null) {
            cefapp.dispose();
            cefApp = null;
         }

         LOGGER.info("[webscreen] CEF остановлен при выходе.");
      } catch (Throwable throwable) {
         LOGGER.error("[webscreen] Ошибка при остановке CEF", throwable);
      }
   }
}

package com.example.client;

import com.example.WebScreenBlocks;
import com.example.WebScreenInput;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public class ExampleModClient implements ClientModInitializer {
   private static int tickCounter;

   public void onInitializeClient() {
      CefBootstrap.initAsync();
      BlockEntityRendererRegistry.register(WebScreenBlocks.WEB_SCREEN_BE, WebScreenRenderer::new);
      ScreenClientNet.register();
      WebScreenInput.setHandler(ScreenClientNet::sendClick);
      WebScreenInput.setMenuOpener(pos -> Minecraft.getInstance().setScreenAndShow(new WebBrowserScreen(pos)));
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)client -> CefBootstrap.shutdown());
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         if (tickCounter % 5 == 0) {
            ScreenManager.updateAudio();
         }

         if (++tickCounter >= 40) {
            tickCounter = 0;
            ScreenManager.tick();
         }
      });
   }
}

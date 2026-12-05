package com.example.modobozu.client;

import com.example.modobozu.Config;
import com.example.modobozu.ModObozu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

public class ModObozuClient {

    @EventBusSubscriber(modid = ModObozu.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void registerLayerDefinitions(
                net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(
                    ModModelLayers.BOSS_COW,
                    com.example.modobozu.client.model.CowBossModel::createBodyLayer
            );

            event.registerLayerDefinition(
                    ModModelLayers.HAMMER_PROJECTILE,
                    com.example.modobozu.client.model.HammerProjectileModel::createBodyLayer
            );
        }

        @SubscribeEvent
        public static void addLayers(EntityRenderersEvent.AddLayers event) {
            CowRenderer renderer = event.getRenderer(EntityType.COW);
            if (renderer != null) {
                renderer.addLayer(new CowSkinLayer(renderer));
                ModObozu.LOGGER.info(">>> ZAREJESTROWANO WARSTWĘ SKÓRY KROWY! <<<");
            }
        }

        @SubscribeEvent
        public static void registerRenderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(
                    com.example.modobozu.animals.ModEntities.BOSS_COW.get(),
                    com.example.modobozu.client.BossCowRenderer::new
            );

            event.registerEntityRenderer(
                    com.example.modobozu.animals.ModEntities.HAMMER_PROJECTILE.get(),
                    com.example.modobozu.client.HammerProjectileRenderer::new
            );
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                try {
                    InputStream iconStream = ModObozuClient.class.getResourceAsStream(
                            "/assets/modobozu/textures/gui/server_icon.png"
                    );

                    if (iconStream == null) {
                        ModObozu.LOGGER.warn("Could not find window icon at assets/modobozu/textures/gui/server_icon.png");
                        return;
                    }

                    byte[] iconBytes = iconStream.readAllBytes();
                    iconStream.close();

                    ByteBuffer iconBuffer = MemoryUtil.memAlloc(iconBytes.length);
                    iconBuffer.put(iconBytes);
                    iconBuffer.flip();

                    try (MemoryStack stack = MemoryStack.stackPush()) {
                        IntBuffer width = stack.mallocInt(1);
                        IntBuffer height = stack.mallocInt(1);
                        IntBuffer channels = stack.mallocInt(1);

                        ByteBuffer pixels = STBImage.stbi_load_from_memory(
                                iconBuffer, width, height, channels, 4
                        );

                        if (pixels == null) {
                            ModObozu.LOGGER.error("Failed to load window icon: {}", STBImage.stbi_failure_reason());
                            return;
                        }

                        GLFWImage.Buffer icon = GLFWImage.malloc(1, stack);
                        icon.width(width.get(0));
                        icon.height(height.get(0));
                        icon.pixels(pixels);

                        long windowHandle = Minecraft.getInstance().getWindow().getWindow();
                        GLFW.glfwSetWindowIcon(windowHandle, icon);

                        STBImage.stbi_image_free(pixels);
                    }

                    MemoryUtil.memFree(iconBuffer);
                    ModObozu.LOGGER.info(">>> USTAWIONO IKONĘ OKNA! <<<");

                } catch (Exception e) {
                    ModObozu.LOGGER.error("An error occurred while setting the window icon", e);
                }
            });
        }
    }

    @EventBusSubscriber(modid = ModObozu.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static class ClientGameEvents {

        @SubscribeEvent
        public static void onScreenOpen(ScreenEvent.Opening event) {
            // Only intercept the vanilla title screen if the user picked a
            // custom layout. Mode 2 means "let vanilla show through."
            if (event.getScreen() instanceof TitleScreen
                    && !(event.getScreen() instanceof CustomTitleScreen)
                    && Config.MENU_MODE.get() != 2) {
                event.setNewScreen(new CustomTitleScreen(Config.MENU_MODE.get()));
            }
        }

        @SubscribeEvent
        public static void onScreenInit(ScreenEvent.Init.Post event) {
            // When the user is on the real vanilla title screen (because they
            // chose mode 2), add a small button so they can come back.
            if (event.getScreen() instanceof TitleScreen
                    && !(event.getScreen() instanceof CustomTitleScreen)
                    && Config.MENU_MODE.get() == 2) {
                int screenWidth = event.getScreen().width;
                event.addListener(
                        net.minecraft.client.gui.components.Button.builder(
                                net.minecraft.network.chat.Component.literal("Mod Obozu"),
                                b -> {
                                    Config.MENU_MODE.set(0);
                                    Config.SPEC.save();
                                    Minecraft.getInstance().setScreen(new CustomTitleScreen(0));
                                }
                        ).bounds(screenWidth - 110, 5, 100, 20).build()
                );
            }
        }
    }
}
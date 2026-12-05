package com.example.modobozu.client;

import com.example.modobozu.Config;
import com.example.modobozu.ModObozu;
import com.example.modobozu.sound.ModSounds;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import org.lwjgl.glfw.GLFW;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class CustomTitleScreen extends Screen {

    // ------------------------------------------------------------------
    // Layout mode
    // ------------------------------------------------------------------

    private final int menuMode;
    private final boolean centered;

    // ------------------------------------------------------------------
    // Backgrounds
    // ------------------------------------------------------------------

    private static final ResourceLocation SIDEBAR_BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/gui/title_screen/title_background.png");

    private static final ResourceLocation[] CENTERED_BACKGROUNDS = {
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/gui/title_screen/jacek_1.png"),
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/gui/title_screen/jacek_2.png"),
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/gui/title_screen/jacek_3.png"),
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/gui/title_screen/jacek_4.png"),
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/gui/title_screen/jacek_5.png"),
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/gui/title_screen/jacek_6.png"),
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/gui/title_screen/jacek_7.png"),
    };

    private static final int BACKGROUND_TEX_WIDTH  = 2560;
    private static final int BACKGROUND_TEX_HEIGHT = 1440;

    // ------------------------------------------------------------------
    // Other textures
    // ------------------------------------------------------------------

    private static final ResourceLocation LOGO_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/gui/title_logo.png");

    private static final ResourceLocation FREDDY_HEAD_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ModObozu.MODID, "textures/gui/freddy_head.png");

    // ------------------------------------------------------------------
    // Jumpscare frames
    // ------------------------------------------------------------------

    // How many frame_NN.png files you dropped into textures/gui/freddy_scare/.
    // Update this number when you change the frame count.
    private static final int JUMPSCARE_FRAME_COUNT = 15;

    // Dimensions of each frame on disk.
    private static final int JUMPSCARE_TEX_SIZE = 512;

    // Pre-built list of all frame ResourceLocations.
    private static final ResourceLocation[] JUMPSCARE_FRAMES = buildJumpscareFrames();

    private static ResourceLocation[] buildJumpscareFrames() {
        ResourceLocation[] arr = new ResourceLocation[JUMPSCARE_FRAME_COUNT];
        for (int i = 0; i < JUMPSCARE_FRAME_COUNT; i++) {
            arr[i] = ResourceLocation.fromNamespaceAndPath(
                    ModObozu.MODID,
                    "textures/gui/freddy_scare/frame_" + String.format("%02d", i + 1) + ".png"
            );
        }
        return arr;
    }

    private final ResourceLocation chosenBackground;

    // ------------------------------------------------------------------
    // Freddy head config
    // ------------------------------------------------------------------

    private static final int FREDDY_SIZE   = 32;
    private static final int FREDDY_MARGIN = 8;

    // ------------------------------------------------------------------
    // Freddy trigger state
    // ------------------------------------------------------------------

    private int freddyClickCount = 0;
    private int freddyTriggerTarget = randomTarget();

    private boolean jumpscareActive = false;
    private long jumpscareStartMs = 0L;
    private static final long JUMPSCARE_DURATION_MS = 1500L;

    private boolean textBoxOpen = false;
    private EditBox textBoxWidget = null;

    private static int randomTarget() {
        return ThreadLocalRandom.current().nextInt(10, 26);
    }

    // ------------------------------------------------------------------
    // Secret "zupa" trigger
    // ------------------------------------------------------------------

    private static final String SECRET_WORD = "zupa";
    private static final String SECRET_URL  = "https://www.youtube.com/watch?v=Vn8OjZ5jjms";
    private static final StringBuilder SECRET_BUFFER = new StringBuilder();

    public CustomTitleScreen() {
        this(Config.MENU_MODE.get());
    }

    public CustomTitleScreen(int mode) {
        super(Component.literal("Mod Obozu Title Screen"));
        // Clamp so weird config values don't crash the screen.
        this.menuMode = Math.max(0, Math.min(1, mode));
        this.centered = this.menuMode == 1;

        if (this.centered && CENTERED_BACKGROUNDS.length > 0) {
            int pick = ThreadLocalRandom.current().nextInt(CENTERED_BACKGROUNDS.length);
            this.chosenBackground = CENTERED_BACKGROUNDS[pick];
        } else {
            this.chosenBackground = SIDEBAR_BACKGROUND;
        }
    }

    @Override
    protected void init() {
        int buttonWidth = 180;
        int buttonHeight = 22;
        int spacing = 28;

        int buttonX;
        int startY;

        if (centered) {
            buttonX = (this.width - buttonWidth) / 2;
            startY = this.height / 2 - 10;
        } else {
            buttonX = 0;
            startY = this.height / 2 - 10;
        }

        this.addRenderableWidget(new CustomMenuButton(
                buttonX, startY, buttonWidth, buttonHeight,
                Component.literal("Singleplayer"),
                button -> this.minecraft.setScreen(new SelectWorldScreen(this)),
                centered, centered, centered
        ));

        this.addRenderableWidget(new CustomMenuButton(
                buttonX, startY + spacing, buttonWidth, buttonHeight,
                Component.literal("Multiplayer"),
                button -> this.minecraft.setScreen(new JoinMultiplayerScreen(this)),
                centered, centered, centered
        ));

        this.addRenderableWidget(new CustomMenuButton(
                buttonX, startY + (spacing * 2), buttonWidth, buttonHeight,
                Component.literal("Settings"),
                button -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options)),
                centered, centered, centered
        ));

        this.addRenderableWidget(new CustomMenuButton(
                buttonX, startY + (spacing * 3), buttonWidth, buttonHeight,
                Component.literal("Exit"),
                button -> this.minecraft.stop(),
                centered, centered, centered
        ));

        String toggleLabel = centered ? "Wszyscy" : "Wiktor";
        this.addRenderableWidget(new CustomMenuButton(
                this.width - 100, 5, 95, 20,
                Component.literal(toggleLabel),
                button -> {
                    int nextMode = this.menuMode + 1;
                    Config.MENU_MODE.set(nextMode);
                    Config.SPEC.save();
                    if (nextMode >= 2) {
                        // Hand control to the real vanilla title screen.
                        this.minecraft.setScreen(
                                new net.minecraft.client.gui.screens.TitleScreen());
                    } else {
                        this.minecraft.setScreen(new CustomTitleScreen(nextMode));
                    }
                },
                true, true, false
        ));

        if (textBoxOpen) {
            buildTextBoxWidgets();
        }
    }

    // ------------------------------------------------------------------
    // Secret "zupa" trigger
    // ------------------------------------------------------------------

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (textBoxOpen && keyCode == GLFW.GLFW_KEY_ENTER) {
            submitTextBox();
            return true;
        }

        if (textBoxOpen && keyCode == GLFW.GLFW_KEY_ESCAPE) {
            closeTextBox();
            return true;
        }

        if (keyCode >= GLFW.GLFW_KEY_A && keyCode <= GLFW.GLFW_KEY_Z) {
            char c = (char) ('a' + (keyCode - GLFW.GLFW_KEY_A));
            SECRET_BUFFER.append(c);

            if (SECRET_BUFFER.length() > SECRET_WORD.length()) {
                SECRET_BUFFER.deleteCharAt(0);
            }

            if (SECRET_BUFFER.toString().equals(SECRET_WORD)) {
                SECRET_BUFFER.setLength(0);
                triggerSecret();
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void triggerSecret() {
        try {
            Util.getPlatform().openUri(SECRET_URL);
        } catch (Exception e) {
            ModObozu.LOGGER.error("Failed to open secret video", e);
        }
    }

    // ------------------------------------------------------------------
    // Freddy head click / trigger
    // ------------------------------------------------------------------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (jumpscareActive) {
            return true;
        }

        if (button == 0) {
            int freddyX = this.width - FREDDY_SIZE - FREDDY_MARGIN;
            int freddyY = this.height - FREDDY_SIZE - FREDDY_MARGIN;

            if (mouseX >= freddyX && mouseX <= freddyX + FREDDY_SIZE
                    && mouseY >= freddyY && mouseY <= freddyY + FREDDY_SIZE) {
                onFreddyClicked();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void onFreddyClicked() {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(ModSounds.FREDDY_NOSE.get(), 1.0f, 1.0f)
        );

        freddyClickCount++;
        if (freddyClickCount < freddyTriggerTarget) {
            return;
        }

        freddyClickCount = 0;
        freddyTriggerTarget = randomTarget();

        if (ThreadLocalRandom.current().nextBoolean()) {
            triggerJumpscare();
        }
    }

    // ------------------------------------------------------------------
    // Jumpscare
    // ------------------------------------------------------------------

    private void triggerJumpscare() {
        jumpscareActive = true;
        jumpscareStartMs = Util.getMillis();
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(ModSounds.FREDDY_SCREAM.get(), 1.0f, 1.0f)
        );
    }

    // ------------------------------------------------------------------
    // Text box
    // ------------------------------------------------------------------

    private void openTextBox() {
        if (textBoxOpen) return;
        textBoxOpen = true;
        buildTextBoxWidgets();
    }

    private void buildTextBoxWidgets() {
        int boxWidth = 200;
        int boxHeight = 20;
        int boxX = (this.width - boxWidth) / 2;
        int boxY = this.height / 2 - 10;

        textBoxWidget = new EditBox(
                this.font,
                boxX, boxY, boxWidth, boxHeight,
                Component.literal("Wiadomość")
        );
        textBoxWidget.setMaxLength(200);
        textBoxWidget.setHint(Component.literal("Wpisz coś..."));
        this.addRenderableWidget(textBoxWidget);
        textBoxWidget.setFocused(true);

        this.addRenderableWidget(new CustomMenuButton(
                boxX, boxY + 26, boxWidth, 20,
                Component.literal("Zatwierdź"),
                button -> submitTextBox(),
                true, true, false
        ));
    }

    private void submitTextBox() {
        if (textBoxWidget == null) return;
        String text = textBoxWidget.getValue().trim();
        if (text.isEmpty()) {
            closeTextBox();
            return;
        }

        ModObozu.LOGGER.info("[Freddy message] {}", text);
        closeTextBox();
    }

    private void closeTextBox() {
        if (textBoxWidget != null) {
            this.removeWidget(textBoxWidget);
            textBoxWidget = null;
        }
        textBoxOpen = false;
        this.rebuildWidgets();
    }

    // ------------------------------------------------------------------
    // Render
    // ------------------------------------------------------------------

    @Override
    protected void renderBlurredBackground(float partialTick) {
        // Intentionally empty — vanilla blur is fully disabled.
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        drawCover(guiGraphics, chosenBackground);

        guiGraphics.fill(0, 0, this.width, this.height, 0x60000000);

        int sidebarWidth = 180;
        if (!centered) {
            guiGraphics.fill(0, 0, sidebarWidth, this.height, 0x80000000);
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (centered) {
            int logoW = 400;
            int logoH = 100;
            int logoX = (this.width - logoW) / 2;
            int logoY = 25;
            guiGraphics.blit(
                    LOGO_TEXTURE,
                    logoX, logoY,
                    logoW, logoH,
                    0.0F, 0.0F,
                    2048, 512,
                    2048, 512
            );
        } else {
            int logoW = 175;
            int logoH = 70;
            int logoX = (sidebarWidth - logoW) / 2;
            int logoY = 30;
            guiGraphics.blit(
                    LOGO_TEXTURE,
                    logoX, logoY,
                    logoW, logoH,
                    0.0F, 0.0F,
                    2048, 512,
                    2048, 512
            );
        }

        int freddyX = this.width - FREDDY_SIZE - FREDDY_MARGIN;
        int freddyY = this.height - FREDDY_SIZE - FREDDY_MARGIN;
        guiGraphics.blit(
                FREDDY_HEAD_TEXTURE,
                freddyX, freddyY,
                FREDDY_SIZE, FREDDY_SIZE,
                0.0F, 0.0F,
                32, 32,
                32, 32
        );

        // Jumpscare animation
        if (jumpscareActive) {
            long elapsed = Util.getMillis() - jumpscareStartMs;
            if (elapsed >= JUMPSCARE_DURATION_MS) {
                jumpscareActive = false;
            } else {
                // Which frame to show right now.
                float progress = (float) elapsed / (float) JUMPSCARE_DURATION_MS;
                int frameIndex = (int) (progress * JUMPSCARE_FRAME_COUNT);
                if (frameIndex >= JUMPSCARE_FRAME_COUNT) {
                    frameIndex = JUMPSCARE_FRAME_COUNT - 1;
                }
                ResourceLocation frame = JUMPSCARE_FRAMES[frameIndex];

                // Random per-frame screen shake.
                float shakeAmount = 12f;
                float shakeX = (ThreadLocalRandom.current().nextFloat() - 0.5f) * shakeAmount;
                float shakeY = (ThreadLocalRandom.current().nextFloat() - 0.5f) * shakeAmount;

                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(shakeX, shakeY, 0.0f);
                guiGraphics.blit(
                        frame,
                        -16, -16,
                        this.width + 32, this.height + 32,
                        0.0F, 0.0F,
                        JUMPSCARE_TEX_SIZE, JUMPSCARE_TEX_SIZE,
                        JUMPSCARE_TEX_SIZE, JUMPSCARE_TEX_SIZE
                );
                guiGraphics.pose().popPose();
            }
        }
    }

    private void drawCover(GuiGraphics guiGraphics, ResourceLocation texture) {
        int texW = BACKGROUND_TEX_WIDTH;
        int texH = BACKGROUND_TEX_HEIGHT;

        float screenAspect = (float) this.width / this.height;
        float imageAspect  = (float) texW / texH;

        int srcX, srcY, srcW, srcH;
        if (screenAspect > imageAspect) {
            srcW = texW;
            srcH = Math.round(texW / screenAspect);
            srcX = 0;
            srcY = (texH - srcH) / 2;
        } else {
            srcH = texH;
            srcW = Math.round(texH * screenAspect);
            srcX = (texW - srcW) / 2;
            srcY = 0;
        }

        guiGraphics.blit(
                texture,
                0, 0,
                this.width, this.height,
                (float) srcX, (float) srcY,
                srcW, srcH,
                texW, texH
        );
    }

    // ------------------------------------------------------------------
    // Custom banner button
    // ------------------------------------------------------------------

    private static class CustomMenuButton extends Button {
        private static final int CHAMFER_V = 7;
        private static final int CHAMFER_H = 15;
        private static final int TEX_SCALE = 4;

        private static final float OUTER_BORDER_WIDTH = 1.2f;
        private static final float BORDER_GAP         = 1.0f;
        private static final float INNER_BORDER_WIDTH = 1.0f;

        private static final int COLOR_BG_NORMAL   = 0xFF000000;
        private static final int COLOR_BG_HOVER    = 0xFF2D2D2D;
        private static final int COLOR_TEXT_NORMAL = 0xFFB0B0B0;
        private static final int COLOR_TEXT_HOVER  = 0xFFFFFFFF;

        private static final HashMap<String, ResourceLocation> TEXTURE_CACHE = new HashMap<>();
        private static final AtomicInteger TEX_COUNTER = new AtomicInteger();

        private final boolean centeredLabel;
        private final boolean symmetric;
        private final boolean playRandomSound;

        public CustomMenuButton(int x, int y, int width, int height, Component message,
                                OnPress onPress, boolean centeredLabel, boolean symmetric,
                                boolean playRandomSound) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
            this.centeredLabel = centeredLabel;
            this.symmetric = symmetric;
            this.playRandomSound = playRandomSound;
        }

        private static final long SOUND_COOLDOWN_MS = 5000L;
        private static long lastSoundPlayedMs = 0L;

        @Override
        public void playDownSound(SoundManager handler) {
            if (playRandomSound) {
                long now = System.currentTimeMillis();
                if (now - lastSoundPlayedMs < SOUND_COOLDOWN_MS) {
                    return;
                }
                lastSoundPlayedMs = now;

                SoundEvent[] pool = {
                        ModSounds.MENU_1.get(),
                        ModSounds.MENU_2.get(),
                        ModSounds.MENU_3.get()
                };
                SoundEvent pick = pool[ThreadLocalRandom.current().nextInt(pool.length)];
                handler.play(SimpleSoundInstance.forUI(pick, 1.0f, 0.7f));
            } else {
                super.playDownSound(handler);
            }
        }

        @Override
        protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            int bgArgb = this.isHoveredOrFocused() ? COLOR_BG_HOVER : COLOR_BG_NORMAL;
            ResourceLocation tex = getOrBakeTexture(this.width, this.height, bgArgb, this.symmetric);
            int texW = this.width * TEX_SCALE;
            int texH = this.height * TEX_SCALE;

            guiGraphics.blit(
                    tex,
                    this.getX(), this.getY(),
                    this.width, this.height,
                    0.0F, 0.0F,
                    texW, texH,
                    texW, texH
            );

            int textColor = this.isHoveredOrFocused() ? COLOR_TEXT_HOVER : COLOR_TEXT_NORMAL;
            int textY = this.getY() + (this.height - 8) / 2;
            int textX;
            if (centeredLabel) {
                int textW = Minecraft.getInstance().font.width(this.getMessage());
                textX = this.getX() + (this.width - textW) / 2;
            } else {
                textX = this.getX() + 18;
            }
            guiGraphics.drawString(
                    Minecraft.getInstance().font,
                    this.getMessage(),
                    textX, textY, textColor, false
            );
        }

        private static ResourceLocation getOrBakeTexture(int w, int h, int bgArgb, boolean symmetric) {
            String key = w + "x" + h + "|" + symmetric + "|" + Integer.toHexString(bgArgb);
            ResourceLocation cached = TEXTURE_CACHE.get(key);
            if (cached != null) return cached;

            int borderColor = (bgArgb == COLOR_BG_HOVER) ? COLOR_TEXT_HOVER : COLOR_TEXT_NORMAL;
            ResourceLocation fresh = bakeButtonTexture(w, h, bgArgb, borderColor, symmetric);
            TEXTURE_CACHE.put(key, fresh);
            return fresh;
        }

        private static ResourceLocation bakeButtonTexture(int w, int h, int bgArgb, int borderArgb, boolean symmetric) {
            int tw = w * TEX_SCALE;
            int th = h * TEX_SCALE;
            int cv = Math.max(1, CHAMFER_V * TEX_SCALE);
            int ch = Math.max(1, CHAMFER_H * TEX_SCALE);

            int maxCv = (th - 1) / 2;
            if (cv > maxCv) cv = maxCv;
            int maxCh = symmetric ? (tw - 1) / 2 : tw - 1;
            if (ch > maxCh) ch = maxCh;

            float outerBw = OUTER_BORDER_WIDTH * TEX_SCALE;
            float innerBw = INNER_BORDER_WIDTH * TEX_SCALE;
            float gap = BORDER_GAP * TEX_SCALE;

            BufferedImage img = new BufferedImage(tw, th, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);

            Path2D.Float fillPath = bannerPath(tw, th, ch, cv, 0f, symmetric, true);
            g2.setColor(toAwtColor(bgArgb));
            g2.fill(fillPath);

            float outerInset = outerBw / 2f;
            Path2D.Float outerPath = bannerPath(tw, th, ch, cv, outerInset, symmetric, symmetric);
            g2.setColor(toAwtColor(borderArgb));
            g2.setStroke(new BasicStroke(outerBw, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
            g2.draw(outerPath);

            float innerInset = outerBw + gap + innerBw / 2f;
            Path2D.Float innerPath = bannerPath(tw, th, ch, cv, innerInset, symmetric, symmetric);
            g2.setColor(toAwtColor(borderArgb));
            g2.setStroke(new BasicStroke(innerBw, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
            g2.draw(innerPath);

            g2.dispose();

            NativeImage ni = new NativeImage(NativeImage.Format.RGBA, tw, th, false);
            int[] pixels = img.getRGB(0, 0, tw, th, null, 0, tw);
            for (int yy = 0; yy < th; yy++) {
                for (int xx = 0; xx < tw; xx++) {
                    int argb = pixels[yy * tw + xx];
                    int a = (argb >>> 24) & 0xFF;
                    int r = (argb >> 16) & 0xFF;
                    int g = (argb >> 8) & 0xFF;
                    int b = argb & 0xFF;
                    int rgba = (a << 24) | (r << 16) | (g << 8) | b;
                    ni.setPixelRGBA(xx, yy, rgba);
                }
            }

            DynamicTexture dynTex = new DynamicTexture(ni);
            ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(
                    ModObozu.MODID,
                    "dynamic_button/" + TEX_COUNTER.incrementAndGet()
            );
            Minecraft.getInstance().getTextureManager().register(loc, dynTex);
            return loc;
        }

        private static Path2D.Float bannerPath(int tw, int th, int ch, int cv, float d,
                                               boolean symmetric, boolean close) {
            double L = Math.sqrt((double) ch * ch + (double) cv * cv);
            float xShift = (float) (d * (ch - L) / cv);
            float yShift = (float) (d * (L - cv) / ch);

            Path2D.Float path = new Path2D.Float();

            if (symmetric) {
                path.moveTo(ch - xShift, d);
                path.lineTo(tw - ch + xShift, d);
                path.lineTo(tw - d, cv + yShift);
                path.lineTo(tw - d, th - cv - yShift);
                path.lineTo(tw - ch + xShift, th - d);
                path.lineTo(ch - xShift, th - d);
                path.lineTo(d, th - cv - yShift);
                path.lineTo(d, cv + yShift);
                path.closePath();
            } else {
                path.moveTo(close ? d : 0f, d);
                path.lineTo(tw - ch + xShift, d);
                path.lineTo(tw - d, cv + yShift);
                path.lineTo(tw - d, th - cv - yShift);
                path.lineTo(tw - ch + xShift, th - d);
                path.lineTo(close ? d : 0f, th - d);
                if (close) path.closePath();
            }

            return path;
        }

        private static java.awt.Color toAwtColor(int argb) {
            return new java.awt.Color(
                    (argb >> 16) & 0xFF,
                    (argb >> 8) & 0xFF,
                    argb & 0xFF,
                    (argb >>> 24) & 0xFF
            );
        }
    }
}
package pl.pierun.bastionmc.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import pl.pierun.bastionmc.BastionMc;
import pl.pierun.bastionmc.State;

public final class Capes {
    private static final Path DIR = State.DIR.resolve("pelerynki");
    private static final Map<Integer, ResourceLocation> CACHE = new HashMap<>();
    private static final int[][] COLORS = {
            {0x3B1F1F, 0xB08D57}, {0x1E2A3A, 0xC0C7D0}, {0x22301F, 0xD9B44A}, {0x2B2B2B, 0xA23B3B},
            {0x3A2A1A, 0x7FB3D5}, {0x2A1F33, 0xC9A9E0}, {0x14262A, 0x5FD38D}, {0x4A3B2A, 0x2B2B2B},
            {0x5A1E1E, 0xE0C080}, {0x1A1A1A, 0xE8E8E8}
    };
    private static int version;

    private Capes() {
    }

    public static int current() {
        return System.currentTimeMillis() < ClientGame.previewUntil ? ClientGame.previewCape : State.cape();
    }

    public static ResourceLocation texture(int n) {
        return CACHE.computeIfAbsent(n, k -> {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BastionMc.ID, "cape_" + k + "_" + version);
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image(k)));
            return id;
        });
    }

    public static void reload() {
        for (ResourceLocation id : CACHE.values()) Minecraft.getInstance().getTextureManager().release(id);
        CACHE.clear();
        version++;
    }

    private static NativeImage image(int n) {
        Path own = DIR.resolve(n + ".png");
        if (Files.exists(own)) {
            try (InputStream in = Files.newInputStream(own)) {
                return NativeImage.read(in);
            } catch (Exception e) {
            }
        }
        NativeImage img = generate(n);
        Path out = DIR.resolve("wzory").resolve(n + ".png");
        if (!Files.exists(out)) {
            try {
                Files.createDirectories(out.getParent());
                img.writeToFile(out);
            } catch (Exception e) {
            }
        }
        return img;
    }

    private static NativeImage generate(int n) {
        int i = n - 1;
        int pattern = i % 6;
        int[] c = COLORS[(i / 6 + i * 3) % COLORS.length];
        int base = c[0];
        int accent = c[1];
        NativeImage img = new NativeImage(64, 32, true);
        for (int x = 0; x < 64; x++)
            for (int y = 0; y < 32; y++) put(img, x, y, base);
        face(img, 1, pattern, base, accent, n);
        face(img, 12, pattern, base, accent, n);
        return img;
    }

    private static void face(NativeImage img, int ox, int pattern, int base, int accent, int n) {
        for (int x = 0; x < 10; x++) {
            for (int y = 0; y < 16; y++) {
                boolean edge = x == 0 || x == 9 || y == 15;
                boolean on = switch (pattern) {
                    case 0 -> edge;
                    case 1 -> y >= 6 && y <= 8;
                    case 2 -> x == 4 || x == 5;
                    case 3 -> Math.abs(x - 4.5) * 1.4 + 3 > y - 3 && Math.abs(x - 4.5) * 1.4 + 1 < y - 3 && y > 3;
                    case 4 -> x == 4 || x == 5 || y == 5 || y == 6;
                    default -> Math.abs(x - 4.5) + Math.abs(y - 7.5) <= 4 && Math.abs(x - 4.5) + Math.abs(y - 7.5) >= 2.5;
                };
                if (pattern != 0 && edge && n > 6) on = true;
                if (on) put(img, ox + x, 1 + y, accent);
                else if ((x + y) % 7 == 0) put(img, ox + x, 1 + y, shade(base));
            }
        }
    }

    private static int shade(int rgb) {
        int r = Math.min(255, ((rgb >> 16) & 255) + 12);
        int g = Math.min(255, ((rgb >> 8) & 255) + 12);
        int b = Math.min(255, (rgb & 255) + 12);
        return (r << 16) | (g << 8) | b;
    }

    private static void put(NativeImage img, int x, int y, int rgb) {
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        img.setPixelRGBA(x, y, 0xFF000000 | (b << 16) | (g << 8) | r);
    }
}

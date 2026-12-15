package com.redlimerl.detailab.test;

import com.redlimerl.detailab.DetailArmorBar;
import com.redlimerl.detailab.config.DetailArmorBarConfig;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.ChatVisiblity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

/**
 * Equips armor through server commands and reads the armor bar back from HUD screenshots.
 * Each of the 10 armor icons is classified by the colors it contains.
 */
public class DetailArmorBarClientTest implements FabricClientGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("detailab-gametest");

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            world.getServer().runCommand("gamemode survival @a");
            world.getServer().runCommand("time set day");
            // Chat (advancement messages) would cover the armor bar in the screenshots.
            context.runOnClient(client -> client.options.chatVisibility().set(ChatVisiblity.HIDDEN));

            DetailArmorBarConfig.Options options = DetailArmorBar.getConfig().getOptions();
            check(options.toggleArmorTypes, "armor types are shown by default");

            // Full diamond set: 20 armor points, every icon is diamond.
            equip(context, world, "diamond_helmet", "diamond_chestplate", "diamond_leggings", "diamond_boots");
            checkArmorValue(context, 20);
            String[] diamond = armorBar(context, "detailab-full-diamond");
            for (int i = 0; i < 10; i++) {
                check(diamond[i].equals("cyan"), "icon " + i + " of a full diamond set is diamond-colored (was " + diamond[i] + ")");
            }

            // Mixed set, listed from the head down as the mod draws it: red leather helmet (1), iron chestplate (6),
            // golden leggings (3) and diamond boots (3) make 13 points.
            equip(context, world, "leather_helmet[dyed_color=16711680]", "iron_chestplate", "golden_leggings", "diamond_boots");
            checkArmorValue(context, 13);
            String[] mixed = armorBar(context, "detailab-mixed-set");
            check(mixed[0].contains("red"), "the first icon shows the red leather helmet (was " + mixed[0] + ")");
            check(mixed[4].contains("yellow"), "the golden leggings follow the chestplate (icon 4 was " + mixed[4] + ")");
            check(mixed[5].contains("cyan"), "the diamond boots follow the leggings (icon 5 was " + mixed[5] + ")");
            check(mixed[7].equals("empty"), "the rest of the bar shows empty icons (icon 7 was " + mixed[7] + ")");

            // With armor types off, every piece uses the default icon.
            context.runOnClient(client -> options.toggleArmorTypes = false);
            String[] plain = armorBar(context, "detailab-types-off");
            context.runOnClient(client -> options.toggleArmorTypes = true);
            for (int i = 0; i < 7; i++) {
                check(plain[i].equals("gray"), "with armor types off, icon " + i + " is the default icon (was " + plain[i] + ")");
            }

            // The config screen opens.
            context.runOnClient(client -> client.gui.setScreen(new com.redlimerl.detailab.screen.OptionsScreen(null)));
            context.waitForScreen(com.redlimerl.detailab.screen.OptionsScreen.class);
            context.takeScreenshot("detailab-options");
            context.setScreen(() -> null);
        }
    }

    private static void equip(ClientGameTestContext context, TestSingleplayerContext world, String head, String chest, String legs, String feet) {
        world.getServer().runCommand("item replace entity @a armor.head with minecraft:" + head);
        world.getServer().runCommand("item replace entity @a armor.chest with minecraft:" + chest);
        world.getServer().runCommand("item replace entity @a armor.legs with minecraft:" + legs);
        world.getServer().runCommand("item replace entity @a armor.feet with minecraft:" + feet);
        context.waitTicks(5);
    }

    private static void checkArmorValue(ClientGameTestContext context, int expected) {
        int armor = context.computeOnClient(client -> (int) client.player.getAttributeValue(Attributes.ARMOR));
        check(armor == expected, "the player has " + expected + " armor points (has " + armor + ")");
    }

    /** Takes a screenshot and classifies the 10 armor icons above the health bar. */
    private static String[] armorBar(ClientGameTestContext context, String name) {
        context.waitTicks(2);
        int[] layout = context.computeOnClient(client -> new int[]{
                client.getWindow().getGuiScaledWidth(), client.getWindow().getGuiScaledHeight(), client.getWindow().getGuiScale()});
        Path path = context.takeScreenshot(name);
        BufferedImage image;
        try {
            image = ImageIO.read(path.toFile());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        int scale = image.getWidth() / layout[0];
        // Same position as the mod's renderer with one row of hearts.
        int left = layout[0] / 2 - 91;
        int top = layout[1] - 39 - 10;
        String[] icons = new String[10];
        for (int i = 0; i < 10; i++) {
            icons[i] = classify(image, (left + i * 8) * scale, top * scale, 9 * scale);
        }
        LOGGER.info("Armor bar in {}: {}", name, String.join(", ", icons));
        return icons;
    }

    private static String classify(BufferedImage image, int x0, int y0, int size) {
        boolean cyan = false, red = false, yellow = false, gray = false, bright = false;
        for (int y = y0; y < y0 + size; y++) {
            for (int x = x0; x < x0 + size; x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
                if (g > 150 && b > 150 && r < 140) cyan = true;
                else if (r > 150 && g < 80 && b < 80) red = true;
                else if (r > 180 && g > 160 && b < 90) yellow = true;
                else if (r > 150 && Math.abs(r - g) < 20 && Math.abs(g - b) < 20) gray = true;
                if (r + g + b > 300) bright = true;
            }
        }
        StringBuilder found = new StringBuilder();
        if (cyan) found.append("cyan ");
        if (red) found.append("red ");
        if (yellow) found.append("yellow ");
        if (found.isEmpty()) return gray ? "gray" : bright ? "other" : "empty";
        return found.toString().trim();
    }

    private static void check(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError("Check failed: " + what);
        }
        LOGGER.info("ok: {}", what);
    }
}

package cn.nsukmute;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/**
 * 静音状态：保存在 config/nsukmute.properties，切换到静音时停掉正在播的 NPC 语音。
 */
final class MuteState {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String FILE_NAME = "nsukmute.properties";
    private static final String KEY = "muted";

    // NSUK 全部 NPC 语音事件（simukraft 命名空间），用于切换静音时立即停播。
    private static final List<String> NPC_SOUND_PATHS = List.of(
            "npc.hurt.male", "npc.hurt.female",
            "npc.panel.male", "npc.panel.female",
            "npc.greet.male", "npc.greet.female",
            "npc.morning.male", "npc.morning.female",
            "npc.evening.male", "npc.evening.female",
            "npc.sick.male", "npc.sick.female",
            "npc.hire.male", "npc.hire.female",
            "npc.eat.burger.male", "npc.eat.burger.female",
            "npc.eat.bakery.male", "npc.eat.bakery.female",
            "npc.full.male",
            "npc.pregnant", "npc.birth", "npc.infant.sick",
            "npc.yawn", "npc.shears", "npc.build", "npc.flee",
            "npc.chat.male", "npc.chat.female", "npc.chat.infant"
    );

    private static volatile boolean muted;

    private MuteState() {
    }

    static boolean isMuted() {
        return muted;
    }

    static void load() {
        Path file = configFile();
        if (file == null || !Files.isRegularFile(file)) {
            return;
        }
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            properties.load(in);
            muted = Boolean.parseBoolean(properties.getProperty(KEY, "false"));
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("读取 {} 失败，NPC 静音状态按未静音处理", FILE_NAME, e);
        }
    }

    static boolean toggle() {
        muted = !muted;
        save();
        if (muted) {
            stopPlayingNpcSounds();
        }
        return muted;
    }

    private static void save() {
        Path file = configFile();
        if (file == null) {
            return;
        }
        Properties properties = new Properties();
        properties.setProperty(KEY, Boolean.toString(muted));
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream out = Files.newOutputStream(file)) {
                properties.store(out, "NSUK NPC Mute");
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("保存 {} 失败，本次静音状态重启后不保留", FILE_NAME, e);
        }
    }

    private static Path configFile() {
        try {
            return FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);
        } catch (RuntimeException e) {
            LOGGER.warn("取不到 config 目录，NPC 静音状态不持久化", e);
            return null;
        }
    }

    private static void stopPlayingNpcSounds() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }
        for (String path : NPC_SOUND_PATHS) {
            minecraft.getSoundManager().stop(
                    ResourceLocation.fromNamespaceAndPath("simukraft", path),
                    SoundSource.NEUTRAL);
        }
    }
}

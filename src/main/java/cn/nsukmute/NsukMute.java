package cn.nsukmute;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * NSUK NPC 静音：纯客户端附属模组，只拦截 NSUK 的 NPC 语音。
 */
@Mod(value = NsukMute.MOD_ID, dist = Dist.CLIENT)
public final class NsukMute {
    public static final String MOD_ID = "nsukmute";

    public NsukMute(IEventBus modEventBus, ModContainer container) {
        MuteState.load();
        NeoForge.EVENT_BUS.addListener(NsukMute::onPlaySound);
        NeoForge.EVENT_BUS.addListener(SpeakerButtonOverlay::onRender);
        NeoForge.EVENT_BUS.addListener(SpeakerButtonOverlay::onMousePressed);
    }

    // 静音开启时，丢弃 simukraft:npc.* 声音；其他声音不受影响。
    private static void onPlaySound(PlaySoundEvent event) {
        if (!MuteState.isMuted()) {
            return;
        }
        SoundInstance sound = event.getSound();
        if (sound != null && isNpcSound(sound.getLocation())) {
            event.setSound(null);
        }
    }

    static boolean isNpcSound(ResourceLocation location) {
        return location != null
                && "simukraft".equals(location.getNamespace())
                && location.getPath().startsWith("npc.");
    }
}

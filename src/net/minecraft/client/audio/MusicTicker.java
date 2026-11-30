package net.minecraft.client.audio;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ITickable;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import java.util.Random;

import org.apache.commons.lang3.RandomUtils;

public class MusicTicker implements ITickable {
    private final Minecraft mc;
    private ISound currentMusic;
    private int timeUntilNextMusic = 100;

    public MusicTicker(Minecraft mcIn) {
        mc = mcIn;
    }

    public void update() {
        MusicTicker.MusicType musicticker$musictype = mc.getAmbientMusicType();

        if (currentMusic != null) {
            if (!musicticker$musictype.getMusicLocation().equals(currentMusic.getSoundLocation())) {
                mc.getSoundHandler().stopSound(currentMusic);
                timeUntilNextMusic = RandomUtils.nextInt(0, musicticker$musictype.getMinDelay() / 2);
            }

            if (!mc.getSoundHandler().isSoundPlaying(currentMusic)) {
                currentMusic = null;
                timeUntilNextMusic = Math.min(RandomUtils.nextInt(musicticker$musictype.getMinDelay(), musicticker$musictype.getMaxDelay()), timeUntilNextMusic);
            }
        }

        if (currentMusic == null && timeUntilNextMusic-- <= 0) {
            func_181558_a(musicticker$musictype);
        }
    }

    public void func_181558_a(MusicTicker.MusicType p_181558_1_) {
        currentMusic = PositionedSoundRecord.create(p_181558_1_.getMusicLocation());
        mc.getSoundHandler().playSound(currentMusic);
        timeUntilNextMusic = Integer.MAX_VALUE;
    }

    public void func_181557_a() {
        if (currentMusic != null) {
            mc.getSoundHandler().stopSound(currentMusic);
            currentMusic = null;
            timeUntilNextMusic = 0;
        }
    }

    public enum MusicType {
        MENU(ResourceLocation.of("minecraft:music.menu"), 20, 600),
        GAME(ResourceLocation.of("minecraft:music.game"), 12000, 24000),
        CREATIVE(ResourceLocation.of("minecraft:music.game.creative"), 1200, 3600),
        CREDITS(ResourceLocation.of("minecraft:music.game.end.credits"), Integer.MAX_VALUE, Integer.MAX_VALUE),
        NETHER(ResourceLocation.of("minecraft:music.game.nether"), 1200, 3600),
        END_BOSS(ResourceLocation.of("minecraft:music.game.end.dragon"), 0, 0),
        END(ResourceLocation.of("minecraft:music.game.end"), 6000, 24000);

        private final ResourceLocation musicLocation;
        private final int minDelay;
        private final int maxDelay;

        MusicType(ResourceLocation location, int minDelayIn, int maxDelayIn) {
            musicLocation = location;
            minDelay = minDelayIn;
            maxDelay = maxDelayIn;
        }

        public ResourceLocation getMusicLocation() {
            return musicLocation;
        }

        public int getMinDelay() {
            return minDelay;
        }

        public int getMaxDelay() {
            return maxDelay;
        }
    }
}

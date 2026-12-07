package com.teamvisuals;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.libc.LibCStdlib;

import java.io.File;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.Arrays;

/** Свои .ogg из папки teamvisuals_music (OGG Vorbis). */
public final class Music {
    private static File[] files = new File[0];
    private static long scanned;
    private static int source, buffer;
    private static double length;
    private static volatile Decoded ready;
    private static volatile boolean loading;
    private static volatile String error;

    private record Decoded(ShortBuffer data, int channels, int rate) { }

    public static File folder() {
        File dir = FabricLoader.getInstance().getGameDir().resolve("teamvisuals_music").toFile();
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    private static void scan() {
        if (System.currentTimeMillis() - scanned < 3000) return;
        scanned = System.currentTimeMillis();
        File[] found = folder().listFiles((d, n) -> n.toLowerCase().endsWith(".ogg"));
        files = found == null ? new File[0] : found;
        Arrays.sort(files);
    }

    public static String name(int offset) {
        scan();
        if (files.length == 0) return RECORDS[Math.floorMod(Config.get("track") + offset, RECORDS.length)];
        String name = files[Math.floorMod(Config.get("track") + offset, files.length)].getName();
        name = name.substring(0, name.length() - 4);
        return name.length() > 14 ? name.substring(0, 13) + "." : name;
    }

    public static boolean playing() { return source != 0 || record != null; }

    private static final String[] RECORDS = {"13", "cat", "blocks", "chirp", "far", "mall", "mellohi", "stal", "strad", "ward", "wait"};
    private static final int[] SECONDS = {178, 185, 345, 185, 174, 197, 96, 150, 188, 251, 238};
    private static SoundInstance record;
    private static long recordStart;

    private static int count() { return files.length == 0 ? RECORDS.length : files.length; }

    private static void playRecord() {
        int i = Math.floorMod(Config.get("track"), RECORDS.length);
        SoundEvent sound = SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("music_disc." + RECORDS[i]));
        record = SimpleSoundInstance.forUI(sound, Config.get("musicSpeed") / 100f, Config.get("musicVolume") / 100f);
        recordStart = System.currentTimeMillis();
        Minecraft.getInstance().getSoundManager().play(record);
    }

    public static void stop() {
        if (record != null) {
            Minecraft.getInstance().getSoundManager().stop(record);
            record = null;
        }
        if (source != 0) {
            AL10.alSourceStop(source);
            AL10.alDeleteSources(source);
            AL10.alDeleteBuffers(buffer);
            source = 0;
        }
    }

    public static void toggle() {
        if (playing()) stop();
        else play();
    }

    public static void skip(int direction) {
        scan();
        Config.set("track", Math.floorMod(Config.get("track") + direction, count()));
        play();
    }

    public static void play() {
        stop();
        scanned = 0;
        scan();
        if (files.length == 0) { // своих файлов нет - играют пластинки из игры
            playRecord();
            return;
        }
        if (loading) return;
        File file = files[Math.floorMod(Config.get("track"), files.length)];
        loading = true;
        // большой файл читаем в отдельном потоке, чтобы игра не зависала
        new Thread(() -> {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                IntBuffer channels = stack.mallocInt(1), rate = stack.mallocInt(1);
                ShortBuffer data = STBVorbis.stb_vorbis_decode_filename(file.getAbsolutePath(), channels, rate);
                if (data == null) error = file.getName() + ": это не OGG Vorbis";
                else ready = new Decoded(data, channels.get(0), rate.get(0));
            } finally {
                loading = false;
            }
        }, "TeamVisuals-music").start();
    }

    public static void apply() {
        if (source == 0) return;
        AL10.alSourcef(source, AL10.AL_GAIN, Config.get("musicVolume") / 100f);
        AL10.alSourcef(source, AL10.AL_PITCH, Config.get("musicSpeed") / 100f);
    }

    public static void tick() {
        if (error != null) {
            TeamVisuals.say(error);
            error = null;
        }
        // пластинка доиграла - включаем следующую
        if (record != null && System.currentTimeMillis() - recordStart > 2000 && !Minecraft.getInstance().getSoundManager().isActive(record)) {
            skip(1);
        }
        Decoded d = ready;
        if (d != null) {
            ready = null;
            stop();
            buffer = AL10.alGenBuffers();
            AL10.alBufferData(buffer, d.channels == 1 ? AL10.AL_FORMAT_MONO16 : AL10.AL_FORMAT_STEREO16, d.data, d.rate);
            length = d.data.limit() / (double) d.channels / d.rate;
            LibCStdlib.free(d.data);
            source = AL10.alGenSources();
            AL10.alSourcei(source, AL10.AL_BUFFER, buffer);
            AL10.alSourcei(source, AL10.AL_SOURCE_RELATIVE, AL10.AL_TRUE);
            apply();
            AL10.alSourcePlay(source);
        } else if (source != 0 && AL10.alGetSourcei(source, AL10.AL_SOURCE_STATE) == AL10.AL_STOPPED) {
            skip(1);
        }
    }

    public static float progress() {
        if (record != null) {
            double seconds = (System.currentTimeMillis() - recordStart) / 1000.0 * Config.get("musicSpeed") / 100.0;
            return (float) Math.min(1.0, seconds / SECONDS[Math.floorMod(Config.get("track"), SECONDS.length)]);
        }
        if (source == 0 || length <= 0) return 0;
        return (float) Math.min(1.0, AL10.alGetSourcef(source, AL11.AL_SEC_OFFSET) / length);
    }
}

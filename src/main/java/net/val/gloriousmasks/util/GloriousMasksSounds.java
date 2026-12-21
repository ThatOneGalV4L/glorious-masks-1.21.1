package net.val.gloriousmasks.util;

import net.minecraft.block.jukebox.JukeboxSong;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.val.gloriousmasks.GloriousMasks;

import java.util.LinkedHashMap;
import java.util.Map;

public interface GloriousMasksSounds {
    Map<SoundEvent, Identifier> SOUND_EVENTS = new LinkedHashMap<>();

    SoundEvent ITEM_PAN_HIT = createSoundEvent("item.pan.hit");
    SoundEvent ITEM_PAN_SUPERSLAM = createSoundEvent("item.pan.superslam");
    SoundEvent ITEM_RUSTED_HIT = createSoundEvent("item.rusted.hit");
    SoundEvent ITEM_BONE_HIT = createSoundEvent("item.bone.hit");
    SoundEvent CHEERS = createSoundEvent("music.cheers");

    RegistryKey<JukeboxSong> CHEERS_KEY =
            RegistryKey.of(RegistryKeys.JUKEBOX_SONG, Identifier.of(GloriousMasks.MOD_ID, "cheers"));


    static void initialize() {
        SOUND_EVENTS.keySet().forEach(soundEvent -> Registry.register(Registries.SOUND_EVENT, SOUND_EVENTS.get(soundEvent), soundEvent));
    }

    private static SoundEvent createSoundEvent(String path) {
        SoundEvent soundEvent = SoundEvent.of(Identifier.of(GloriousMasks.MOD_ID, path));
        SOUND_EVENTS.put(soundEvent, Identifier.of(GloriousMasks.MOD_ID, path));
        return soundEvent;
    }
}
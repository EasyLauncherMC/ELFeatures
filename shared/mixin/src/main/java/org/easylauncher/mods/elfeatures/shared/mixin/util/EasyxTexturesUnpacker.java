package org.easylauncher.mods.elfeatures.shared.mixin.util;

import com.mojang.authlib.SignatureState;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.mojang.authlib.properties.Property;
import org.easylauncher.mods.elfeatures.ELFeaturesMod;
import org.easylauncher.mods.elfeatures.texture.TexturesInspector;
import org.easylauncher.mods.elfeatures.texture.model.AuthlibTexturesPayload;
import org.easylauncher.mods.elfeatures.texture.provider.AuthlibEasyxTexturesProvider;

import java.util.Base64;
import java.util.Map;

public final class EasyxTexturesUnpacker {

    private EasyxTexturesUnpacker() {}

    public static MinecraftProfileTextures unpackOrNull(Property property) {
        if (AuthlibEasyxTexturesProvider.DEFERRED_TEXTURES_PROPERTY.equals(property.name())) {
            Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> textures =
                    ELFeaturesMod.authlibEasyxTexturesProvider().loadTexturesMap(property.value());

            if (textures.isEmpty())
                return MinecraftProfileTextures.EMPTY;

            return new MinecraftProfileTextures(
                    textures.get(MinecraftProfileTexture.Type.SKIN),
                    textures.get(MinecraftProfileTexture.Type.CAPE),
                    textures.get(MinecraftProfileTexture.Type.ELYTRA),
                    SignatureState.SIGNED
            );
        }

        try {
            byte[] decodedData = Base64.getDecoder().decode(property.value());
            AuthlibTexturesPayload payload = ELFeaturesMod.authlibEasyxTexturesProvider().parseTexturesPayload(decodedData);
            Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> textures = payload.getTextures();

            boolean foundEasyX = textures.values().stream()
                    .map(MinecraftProfileTexture::getUrl)
                    .anyMatch(TexturesInspector::hasEasyxDomain);

            if (foundEasyX) {
                return new MinecraftProfileTextures(
                        textures.get(MinecraftProfileTexture.Type.SKIN),
                        textures.get(MinecraftProfileTexture.Type.CAPE),
                        textures.get(MinecraftProfileTexture.Type.ELYTRA),
                        SignatureState.SIGNED
                );
            }
        } catch (Throwable ignored) {
        }

        return null;
    }

}

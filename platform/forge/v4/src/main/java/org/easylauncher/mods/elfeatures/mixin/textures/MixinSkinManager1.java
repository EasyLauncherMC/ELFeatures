package org.easylauncher.mods.elfeatures.mixin.textures;

import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.SessionService;
import com.mojang.authlib.properties.Property;
import org.easylauncher.mods.elfeatures.shared.mixin.util.EasyxTexturesUnpacker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

public final class MixinSkinManager1 {

    @Mixin(targets = "net/minecraft/client/resources/SkinManager$1")
    public static abstract class V1 {

        @Redirect(
                method = "lambda$load$0(Lnet/minecraft/client/resources/SkinManager$CacheKey;Lcom/mojang/authlib/minecraft/MinecraftSessionService;)Lcom/mojang/authlib/minecraft/MinecraftProfileTextures;",
                at = @At(
                        value = "INVOKE",
                        target = "Lcom/mojang/authlib/minecraft/MinecraftSessionService;unpackTextures(Lcom/mojang/authlib/properties/Property;)Lcom/mojang/authlib/minecraft/MinecraftProfileTextures;"
                )
        )
        private static MinecraftProfileTextures redirect_unpackTextures(
                MinecraftSessionService sessionService,
                Property property
        ) {
            MinecraftProfileTextures easyxTextures = EasyxTexturesUnpacker.unpackOrNull(property);
            return easyxTextures != null ? easyxTextures : sessionService.unpackTextures(property);
        }

    }

    @Mixin(targets = "net/minecraft/client/resources/SkinManager$1")
    public static abstract class V2 {

        @Redirect(
                method = "lambda$load$0(Lnet/minecraft/client/resources/SkinManager$CacheKey;Lnet/minecraft/server/Services;)Lcom/mojang/authlib/minecraft/MinecraftProfileTextures;",
                at = @At(
                        value = "INVOKE",
                        target = "Lcom/mojang/authlib/minecraft/MinecraftSessionService;unpackTextures(Lcom/mojang/authlib/properties/Property;)Lcom/mojang/authlib/minecraft/MinecraftProfileTextures;"
                )
        )
        private static MinecraftProfileTextures redirect_unpackTextures(
                MinecraftSessionService sessionService,
                Property property
        ) {
            MinecraftProfileTextures easyxTextures = EasyxTexturesUnpacker.unpackOrNull(property);
            return easyxTextures != null ? easyxTextures : sessionService.unpackTextures(property);
        }

    }

    @Mixin(targets = "net/minecraft/client/resources/SkinManager$1")
    public static abstract class V3 {

        @Redirect(
                method = "lambda$load$0(Lnet/minecraft/client/resources/SkinManager$CacheKey;Lnet/minecraft/server/Services;)Lcom/mojang/authlib/minecraft/MinecraftProfileTextures;",
                at = @At(
                        value = "INVOKE",
                        target = "Lcom/mojang/authlib/minecraft/SessionService;unpackTextures(Lcom/mojang/authlib/properties/Property;)Lcom/mojang/authlib/minecraft/MinecraftProfileTextures;"
                )
        )
        private static MinecraftProfileTextures redirect_unpackTextures(
                SessionService sessionService,
                Property property
        ) {
            MinecraftProfileTextures easyxTextures = EasyxTexturesUnpacker.unpackOrNull(property);
            return easyxTextures != null ? easyxTextures : sessionService.unpackTextures(property);
        }

    }

}

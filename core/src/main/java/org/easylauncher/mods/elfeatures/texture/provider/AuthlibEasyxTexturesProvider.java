package org.easylauncher.mods.elfeatures.texture.provider;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import org.easylauncher.mods.elfeatures.util.UsernameValidator;

import java.util.Locale;

public final class AuthlibEasyxTexturesProvider extends AuthlibTexturesProviderBase<String> {

    public static final String DEFERRED_TEXTURES_PROPERTY = "elfeatures:easyx";

    public AuthlibEasyxTexturesProvider(String userAgent) {
        super(userAgent);
    }

    public Property deferredTexturesProperty(GameProfile profile) {
        String username = keyFromProfile(profile);
        return validateKey(username)
                ? new Property(DEFERRED_TEXTURES_PROPERTY, username.toLowerCase(Locale.ROOT))
                : null;
    }

    @Override
    protected String keyFromProfile(GameProfile profile) {
        return profile != null ? nameOfProfile(profile) : null;
    }

    @Override
    protected String formatTexturesUrl(String username) {
        return formatEasyxTexturesUrl(username);
    }

    @Override
    protected boolean validateKey(String username) {
        return UsernameValidator.isValidUsername(username);
    }

}

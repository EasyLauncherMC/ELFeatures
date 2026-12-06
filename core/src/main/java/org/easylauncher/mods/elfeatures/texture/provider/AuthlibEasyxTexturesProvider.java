package org.easylauncher.mods.elfeatures.texture.provider;

import com.mojang.authlib.GameProfile;
import org.easylauncher.mods.elfeatures.util.UsernameValidator;

public final class AuthlibEasyxTexturesProvider extends AuthlibTexturesProviderBase<String> {

    public AuthlibEasyxTexturesProvider(String userAgent) {
        super(userAgent);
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

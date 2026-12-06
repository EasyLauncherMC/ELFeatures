package org.easylauncher.mods.elfeatures.texture.provider;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import lombok.SneakyThrows;
import org.easylauncher.mods.elfeatures.logging.LoggerAdapter;
import org.easylauncher.mods.elfeatures.texture.model.TexturesData;
import org.easylauncher.mods.elfeatures.util.ExpiringCache;
import org.easylauncher.mods.elfeatures.util.UuidTypeAdapter;

import java.io.DataInputStream;
import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

abstract class TexturesProviderBase<K, D extends TexturesData, P> {

    protected static final String EASYX_TEXTURES_URL_PATTERN = "http://textures.easyxcdn.net/users/%s/%s/%s.json";
    protected static final String MOJANG_TEXTURES_URL_PATTERN = "https://sessionserver.mojang.com/session/minecraft/profile/%s";

    protected static final int CONNECT_TIMEOUT_MS = 3000;
    protected static final int READ_TIMEOUT_MS = 3000;
    private static final int MAX_ATTEMPTS = 3;
    private static final char[] HEX_DIGITS = "0123456789abcdef".toCharArray();

    protected final String userAgent;
    protected final LoggerAdapter logger;
    protected final Gson gson;
    protected final ExpiringCache<K, D> texturesCache;

    TexturesProviderBase(String userAgent) {
        this.userAgent = userAgent;
        this.logger = LoggerAdapter.of(getClass());
        this.gson = new GsonBuilder().registerTypeAdapter(UUID.class, new UuidTypeAdapter()).create();
        this.texturesCache = new ExpiringCache<>(60L, TimeUnit.SECONDS, this::load);
    }

    protected abstract K keyFromProfile(GameProfile profile);

    protected abstract String formatTexturesUrl(K key);

    protected abstract D emptyTexturesData();

    public abstract P parseTexturesPayload(byte[] rawResponseBody);

    protected abstract D parseTexturesData(K key, byte[] rawResponseBody);

    protected boolean validateKey(K key) {
        return key != null;
    }

    private D load(K key) {
        if (!validateKey(key))
            return emptyTexturesData();

        // whatever comes back is cached, so a single dropped request would leave the player without a skin
        for (int attempt = 1; ; attempt++) {
            try {
                return request(key);
            } catch (IOException cause) {
                if (attempt == MAX_ATTEMPTS) {
                    logger.warn("Textures for '{}' not loaded: {}", key, cause);
                    return emptyTexturesData();
                }

                logger.info(
                        "Textures for '{}' not loaded (attempt {} of {}), retrying: {}",
                        key, attempt, MAX_ATTEMPTS, cause
                );
            } catch (Exception cause) {
                logger.warn("Textures for '{}' not loaded: {}", key, cause);
                return emptyTexturesData();
            }
        }
    }

    private D request(K key) throws Exception {
        byte[] rawResponseBody = fetch(formatTexturesUrl(key), key);
        return rawResponseBody != null ? parseTexturesData(key, rawResponseBody) : emptyTexturesData();
    }

    /** The body of a 200 response, or {@code null} for any other; a server error is thrown to be retried. */
    protected final byte[] fetch(String rawUrl, Object key) throws Exception {
        URL url = new URI(rawUrl).toURL();
        URLConnection urlConnection = url.openConnection();
        if (!(urlConnection instanceof HttpURLConnection))
            return null;

        HttpURLConnection httpConnection = (HttpURLConnection) urlConnection;
        httpConnection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        httpConnection.setReadTimeout(READ_TIMEOUT_MS);
        httpConnection.setUseCaches(false);
        httpConnection.setRequestProperty("User-Agent", userAgent);

        int responseCode = httpConnection.getResponseCode();
        if (responseCode >= 500)
            throw new IOException("Server error (response code: " + responseCode + ")");

        if (responseCode != 200) {
            logger.info("Textures for '{}' not found (response code: {})", key, responseCode);
            return null;
        }

        int contentLength = httpConnection.getContentLength();
        if (contentLength <= 0) {
            logger.info("Textures for '{}' not found (invalid content length: {})", key, contentLength);
            return null;
        }

        // a single read() hands back whatever has arrived so far, which can be less than the whole body
        try (DataInputStream inputStream = new DataInputStream(httpConnection.getInputStream())) {
            byte[] rawResponseBody = new byte[contentLength];
            inputStream.readFully(rawResponseBody);
            return rawResponseBody;
        }
    }

    public Property loadTexturesProperty(GameProfile profile) {
        return loadTexturesProperty(keyFromProfile(profile));
    }

    public Property loadTexturesProperty(K key) {
        logger.info("Requesting textures property for '{}'", key);
        D loaded = texturesCache.get(key);

        String propertyValue = loaded != null ? loaded.getPropertyValue() : null;
        return propertyValue != null ? new Property("textures", propertyValue) : null;
    }

    // -------------- INTERNAL -----------------------------------------------------------------------------------------

    protected static String formatEasyxTexturesUrl(String username) {
        String hash = sha1Hex(username.toLowerCase(Locale.ROOT));
        return String.format(
                EASYX_TEXTURES_URL_PATTERN,
                hash.substring(0, 2),
                hash.substring(2, 4),
                hash
        );
    }

    private static String sha1Hex(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-1").digest(value.getBytes(StandardCharsets.UTF_8));
            char[] hex = new char[digest.length * 2];

            for (int i = 0; i < digest.length; i++) {
                int b = digest[i] & 0xFF;
                hex[i * 2] = HEX_DIGITS[b >>> 4];
                hex[i * 2 + 1] = HEX_DIGITS[b & 0x0F];
            }

            return new String(hex);
        } catch (NoSuchAlgorithmException cause) {
            throw new RuntimeException(cause);
        }
    }

    @SneakyThrows
    protected final UUID idOfProfile(GameProfile profile) {
        return GameProfileAccessors.ID != null
                ? (UUID) GameProfileAccessors.ID.invoke(profile)
                : profile.getId();
    }

    @SneakyThrows
    protected final String nameOfProfile(GameProfile profile) {
        return GameProfileAccessors.NAME != null
                ? (String) GameProfileAccessors.NAME.invoke(profile)
                : profile.getName();
    }

    /**
     * GameProfile is a record starting from authlib 7.x.
     *
     * <p>Looked up on first use rather than when a provider loads: 1.6 has no authlib, and a provider of it has to
     * load all the same.
     */
    private static final class GameProfileAccessors {

        private static final MethodHandle ID = findAccessorOrNull("id", UUID.class);
        private static final MethodHandle NAME = findAccessorOrNull("name", String.class);

        private static MethodHandle findAccessorOrNull(String name, Class<?> type) {
            try {
                MethodHandles.Lookup lookup = MethodHandles.publicLookup().in(GameProfile.class);
                return lookup.findVirtual(GameProfile.class, name, MethodType.methodType(type));
            } catch (NoSuchMethodException ignored) {
                return null;
            } catch (IllegalAccessException ex) {
                throw new RuntimeException(ex);
            }
        }

    }

}

package auth;

import org.pac4j.core.util.serializer.Serializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A class to always use the primary serializer to serialize a value, but allow a fallback
 * deserializer if the bytes passed in were serialized with an alternate scheme. Used to allow
 * decoding session cookies written by an older serializer (pac4j {@code JavaSerializer}) without
 * invalidating the session; the session will be re-serialized with the new scheme upon update.
 *
 * <p>This decorator exists for a single release cycle to bridge users from {@code JavaSerializer}
 * to {@code JsonSerializer}. See the follow-up cleanup issue tracked alongside the Shiro / legacy
 * AES fallback removal.
 */
public class FallbackSerializer implements Serializer {
  private static final Logger logger = LoggerFactory.getLogger(FallbackSerializer.class);

  private final Serializer primary;
  private final Serializer fallback;

  public FallbackSerializer(Serializer primary, Serializer fallback) {
    this.primary = primary;
    this.fallback = fallback;
  }

  @Override
  public byte[] serializeToBytes(Object o) {
    return primary.serializeToBytes(o);
  }

  @Override
  public String serializeToString(Object o) {
    return primary.serializeToString(o);
  }

  @Override
  public Object deserializeFromBytes(byte[] bytes) {
    // pac4j's AbstractSerializer.deserializeFromBytes catches parse exceptions internally,
    // logs them, and returns null. So we fall back on null OR a thrown exception.
    try {
      Object result = primary.deserializeFromBytes(bytes);
      if (result != null) {
        logger.debug(
            "FallbackSerializer: deserialized via primary ({})", primary.getClass().getName());
        return result;
      }
    } catch (RuntimeException e) {
      // fall through to fallback
    }
    Object result = fallback.deserializeFromBytes(bytes);
    logger.debug(
        "FallbackSerializer: deserialized via fallback ({})", fallback.getClass().getName());
    return result;
  }

  @Override
  public Object deserializeFromString(String value) {
    try {
      Object result = primary.deserializeFromString(value);
      if (result != null) {
        logger.debug(
            "FallbackSerializer: deserialized via primary ({})", primary.getClass().getName());
        return result;
      }
    } catch (RuntimeException e) {
      // fall through to fallback
    }
    Object result = fallback.deserializeFromString(value);
    logger.debug(
        "FallbackSerializer: deserialized via fallback ({})", fallback.getClass().getName());
    return result;
  }
}

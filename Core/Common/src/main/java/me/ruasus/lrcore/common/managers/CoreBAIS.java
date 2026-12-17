package me.ruasus.lrcore.common.managers;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;

public class CoreBAIS extends DataInputStream {
  public CoreBAIS(final byte[] data) {
    super(new ByteArrayInputStream(data));
  }

  public <T extends Enum<T>> T readEnum(final Class<T> type) throws IOException {
    return type.getEnumConstants()[readUnsignedByte()];
  }
}
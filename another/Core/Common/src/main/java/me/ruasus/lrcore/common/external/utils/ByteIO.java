package me.ruasus.lrcore.common.external.utils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public final class ByteIO {
  private ByteIO() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static byte[] from(final Object... args) {
    try (
      ByteArrayOutputStream b = new ByteArrayOutputStream();
      DataOutputStream out = new DataOutputStream(b)
    ) {
      for (Object arg : args)
        switch (arg) {
          case Boolean bool -> out.writeBoolean(bool);
          case Byte by -> out.writeByte(by);
          case Double d -> out.writeDouble(d);
          case Enum<?> e -> out.writeByte(e.ordinal());
          case Float f -> out.writeFloat(f);
          case Integer i -> out.writeInt(i);
          case Long l -> out.writeLong(l);
          case Short s -> out.writeShort(s);
          case String s -> out.writeUTF(s);
          default -> throw new IllegalArgumentException("Unsupported type: " + arg.getClass().getName());
        }
      return b.toByteArray();
    } catch (Exception e) {
      throw new RuntimeException("Failed to serialize arguments.", e);
    }
  }

  public static final class In extends DataInputStream {
    public In(final byte[] data) {
      super(new ByteArrayInputStream(data));
    }

    public <T extends Enum<T>> T readEnum(final Class<T> type) throws IOException {
      return type.getEnumConstants()[readUnsignedByte()];
    }
  }
}
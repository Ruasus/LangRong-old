package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;

public class CorruptedFileException extends IOException {
  public CorruptedFileException(String message, Throwable cause) {
    super(message, cause);
  }
}
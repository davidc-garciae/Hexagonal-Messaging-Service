package com.pragma.powerup.domain.spi;

public interface ISMSProviderPort {
  /** Envía un SMS y devuelve el id del mensaje del proveedor si fue exitoso. */
  String send(String toPhoneNumber, String message) throws Exception;
}

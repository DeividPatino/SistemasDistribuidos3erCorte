package com.jcaa.usersmanagement.infrastructure.adapter.email;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("local")
public class LocalEmailSenderAdapter implements EmailSenderPort {

  @Override
  public void send(final EmailDestinationModel destination) {
    log.warn("Correo omitido: Brevo no está habilitado en el perfil local.");
  }
}

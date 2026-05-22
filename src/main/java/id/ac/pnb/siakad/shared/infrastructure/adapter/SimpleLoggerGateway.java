package id.ac.pnb.siakad.shared.infrastructure.adapter;

import org.slf4j.Logger;

import id.ac.pnb.siakad.shared.application.gateway.LoggerGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SimpleLoggerGateway implements LoggerGateway {

  private final Logger logger;

  @Override
  public void info(String message) {
    logger.info(message);
  }

  @Override
  public void warn(String message) {
    logger.warn(message);
  }

  @Override
  public void error(String message) {
    logger.error(message);
  }

  @Override
  public void info(String format, Object... arguments) {
    logger.info(format, arguments);
  }

  @Override
  public void warn(String format, Object... arguments) {
    logger.warn(format, arguments);
  }

  @Override
  public void error(String format, Object... arguments) {
    logger.error(format, arguments);
  }
}

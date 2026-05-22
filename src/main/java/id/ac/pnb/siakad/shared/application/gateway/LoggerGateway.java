package id.ac.pnb.siakad.shared.application.gateway;

public interface LoggerGateway {

  void info(String message);

  void warn(String message);

  void error(String message);

  void info(String format, Object... arguments);

  void warn(String format, Object... arguments);

  void error(String format, Object... arguments);
}

package id.ac.pnb.siakad.shared.infrastructure.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import id.ac.pnb.siakad.shared.application.port.LoggerGateway;

@ExtendWith(MockitoExtension.class)
class FidoAaguidProviderTest {

  @Mock
  private LoggerGateway logger;

  private FidoAaguidProvider provider;

  @BeforeEach
  void setUp() {
    provider = new FidoAaguidProvider(logger);
    provider.init();
  }

  @Test
  void testStaticFallbacks() {
    assertEquals("Windows Hello", provider.getDeviceName("6028b01a-b09a-4c24-af84-f7b6b0a61ec2"));
    assertEquals("Google Password Manager", provider.getDeviceName("ea9b8d66-4d01-1d21-3ce4-b6b48cb575d4"));
    assertEquals("Security Key / Authenticator", provider.getDeviceName("non-existent-aaguid"));
  }

  @Test
  void testAsciiHexFallback() {
    assertEquals("Proton Pass", provider.getDeviceName("50726f74-6f6e-5061-7373-50726f746f6e"));
  }

  @Test
  void testNormalizationAndCache() {
    String googleName = provider.getDeviceName("ea9b8d66-4d01-1d21-3ce4-b6b48cb575d4");
    assertNotNull(googleName);
    assertNotEquals("Security Key / Authenticator", googleName);

    assertEquals(googleName, provider.getDeviceName("ea9b8d664d011d213ce4b6b48cb575d4"));
    assertEquals(googleName, provider.getDeviceName("EA9B8D66-4D01-1D21-3CE4-B6B48CB575D4"));
  }
}

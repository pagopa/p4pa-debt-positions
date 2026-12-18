package it.gov.pagopa.pu.debtpositions.connector.migration.config;

import it.gov.pagopa.pu.debtpositions.config.json.JsonConfig;
import it.gov.pagopa.pu.debtpositions.connector.BaseApiHolderTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MigrationApisHolderTest extends BaseApiHolderTest {
  @Mock
  private RestTemplateBuilder restTemplateBuilderMock;

  private MigrationApisHolder apisHolder;
  private MigrationApiClientConfig apiClientConfig;

  @BeforeEach
  void setUp() {
    apiClientConfig = MigrationApiClientConfig.builder()
      .baseUrl("http://example.com")
      .maxAttempts(3)
      .printBodyWhenError(true)
      .build();
    apisHolder = new MigrationApisHolder(apiClientConfig, restClientBuilder, new JsonConfig().objectMapperJackson3());

    verifyApplicationNameConfiguration(apisHolder.getDebtPositionTypeOrgOperatorsApi(null));
  }

  @Test
  void testRetryConfiguration() {
    assertRetry(apiClientConfig,
      accessToken -> apisHolder.getDebtPositionTypeOrgOperatorsApi(accessToken)
        .getUnconsumedDebtPositionTypeOrgIds(1L, "fiscalCode")
    );
  }

  @Test
  void testClientErrorHandling() {
    assertClientErrorTranscodedWithoutRetry(accessToken -> apisHolder.getDebtPositionTypeOrgOperatorsApi(accessToken)
        .getUnconsumedDebtPositionTypeOrgIds(1L, "fiscalCode")
    );
  }

  @Test
  void whenGetDebtPositionTypeOrgOperatorsApiThenAuthenticationShouldBeSetInThreadSafeMode() throws InterruptedException {
    assertAuthenticationShouldBeSetInThreadSafeMode(
      accessToken -> apisHolder.getDebtPositionTypeOrgOperatorsApi(accessToken)
        .getUnconsumedDebtPositionTypeOrgIds(1L, "fiscalCode"),
      apisHolder::unload);
  }
}

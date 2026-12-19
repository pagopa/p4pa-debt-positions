package it.gov.pagopa.pu.debtpositions.connector.migration.config;

import it.gov.pagopa.pu.debtpositions.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.pu.debtpositions.connector.migration.mapper.MigrationErrorDTOMapper;
import it.gov.pagopa.pu.migration.client.generated.DebtPositionTypeOrgOperatorsApi;
import it.gov.pagopa.pu.migration.dto.generated.ErrorDTO;
import it.gov.pagopa.pu.migration.generated.ApiClient;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Service
public class MigrationApisHolder {

  private final ThreadLocal<String> bearerTokenHolder = new ThreadLocal<>();

  private final DebtPositionTypeOrgOperatorsApi debtPositionTypeOrgOperatorsApi;

  public MigrationApisHolder (
    MigrationApiClientConfig clientConfig,
    RestClient.Builder restClientBuilder,
    JsonMapper jsonMapper
  ) {
    RestClient restClient = clientConfig.buildRestClient(restClientBuilder,
      new HttpClientErrorJsonBodyHandler<>(jsonMapper, "MIGRATION", ErrorDTO.class, MigrationErrorDTOMapper::map));
    ApiClient apiClient = new ApiClient(restClient);
    apiClient.setBasePath(clientConfig.getBaseUrl());
    apiClient.setBearerToken(bearerTokenHolder::get);

    this.debtPositionTypeOrgOperatorsApi = new DebtPositionTypeOrgOperatorsApi(apiClient);
  }

  @PreDestroy
  public void unload() {
    bearerTokenHolder.remove();
  }

  public DebtPositionTypeOrgOperatorsApi getDebtPositionTypeOrgOperatorsApi(String accessToken){
    return getApi(accessToken, debtPositionTypeOrgOperatorsApi);
  }

  private <T> T getApi(String accessToken, T api) {
    bearerTokenHolder.set(accessToken);
    return api;
  }
}

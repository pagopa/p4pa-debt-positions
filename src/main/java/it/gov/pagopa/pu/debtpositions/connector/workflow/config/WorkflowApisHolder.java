package it.gov.pagopa.pu.debtpositions.connector.workflow.config;

import it.gov.pagopa.pu.debtpositions.config.rest.HttpClientErrorJsonBodyHandler;
import it.gov.pagopa.pu.debtpositions.connector.workflow.mapper.WorkflowErrorDTOMapper;
import it.gov.pagopa.pu.workflowhub.client.generated.DebtPositionApi;
import it.gov.pagopa.pu.workflowhub.client.generated.WorkflowApi;
import it.gov.pagopa.pu.workflowhub.client.generated.WorkflowTypeOrgEntityControllerApi;
import it.gov.pagopa.pu.workflowhub.dto.generated.WorkflowErrorDTO;
import it.gov.pagopa.pu.workflowhub.generated.ApiClient;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Service
public class WorkflowApisHolder {

  private final DebtPositionApi debtPositionApi;

  private final WorkflowApi workflowApi;

  private final WorkflowTypeOrgEntityControllerApi workflowTypeOrgEntityControllerApi;

  private final ThreadLocal<String> bearerTokenHolder = new ThreadLocal<>();

  public WorkflowApisHolder(
    WorkflowApiClientConfig clientConfig,
    RestClient.Builder restClientBuilder,
    JsonMapper jsonMapper
  ) {
    RestClient restClient = clientConfig.buildRestClient(restClientBuilder,
      new HttpClientErrorJsonBodyHandler<>(jsonMapper, "WORKFLOW-HUB", WorkflowErrorDTO.class, WorkflowErrorDTOMapper::map));
    ApiClient apiClient = new ApiClient(restClient);
    apiClient.setBasePath(clientConfig.getBaseUrl());
    apiClient.setBearerToken(bearerTokenHolder::get);

    this.debtPositionApi = new DebtPositionApi(apiClient);
    this.workflowApi = new WorkflowApi(apiClient);
    this.workflowTypeOrgEntityControllerApi = new WorkflowTypeOrgEntityControllerApi(apiClient);
  }

  @PreDestroy
  public void unload() {
    bearerTokenHolder.remove();
  }

  public DebtPositionApi getDebtPositionApi(String accessToken) {
    return getApi(accessToken, debtPositionApi);
  }

  public WorkflowApi getWorkflowApi(String accessToken) {
    return getApi(accessToken, workflowApi);
  }

  public WorkflowTypeOrgEntityControllerApi getWorkflowTypeOrgEntityControllerApi(String accessToken) {
    return getApi(accessToken, workflowTypeOrgEntityControllerApi);
  }

  private <T> T getApi(String accessToken, T api) {
    bearerTokenHolder.set(accessToken);
    return api;
  }
}

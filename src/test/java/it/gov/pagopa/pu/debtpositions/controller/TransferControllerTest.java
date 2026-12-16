package it.gov.pagopa.pu.debtpositions.controller;

import io.micrometer.tracing.Tracer;
import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.PostalIbanVerifyResponse;
import it.gov.pagopa.pu.debtpositions.dto.generated.TransferReportedRequest;
import it.gov.pagopa.pu.debtpositions.service.TaxonomyValidatorService;
import it.gov.pagopa.pu.debtpositions.service.TransferService;
import it.gov.pagopa.pu.debtpositions.service.statusalign.DebtPositionHierarchyStatusAlignerService;
import it.gov.pagopa.pu.debtpositions.utils.SecurityUtilsTest;
import it.gov.pagopa.pu.workflowhub.dto.generated.WorkflowCreatedDTO;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

import static it.gov.pagopa.pu.debtpositions.utils.faker.DebtPositionFaker.buildDebtPositionDTO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferControllerImpl.class)
@AutoConfigureMockMvc(addFilters = false)
class TransferControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private JsonMapper jsonMapper;

  @MockitoBean
  private DebtPositionHierarchyStatusAlignerService debtPositionHierarchyStatusAlignerService;
  @MockitoBean
  private TaxonomyValidatorService taxonomyValidatorService;
  @MockitoBean
  private TransferService transferServiceMock;
  @MockitoBean
  private Tracer tracerMock;

  private final String accessToken = "ACCESSTOKEN";

  @BeforeEach
  void init(){
    SecurityUtilsTest.configureSecurityContext(accessToken, "USERID");
  }

  @AfterEach
  void clear(){
    SecurityUtilsTest.clearSecurityContext();
  }

  @Test
  void whenNotifyReportedTransferIdThenOk() throws Exception {
    Long transferId = 1L;
    TransferReportedRequest request = new TransferReportedRequest("IUF");
    WorkflowCreatedDTO workflow = new WorkflowCreatedDTO("workflowId", "runId");

    when(debtPositionHierarchyStatusAlignerService.notifyReportedTransferId(transferId, request, accessToken))
      .thenReturn(Pair.of(buildDebtPositionDTO(), workflow));

    MvcResult result = mockMvc.perform(
        put("/transfers/1/reported")
          .contentType(MediaType.APPLICATION_JSON_VALUE)
          .content(jsonMapper.writeValueAsString(request)))
      .andExpect(status().isOk())
      .andExpect(header().string("x-workflow-id", workflow.getWorkflowId()))
      .andExpect(header().string("x-run-id", workflow.getRunId()))
      .andReturn();

    DebtPositionDTO resultResponse = jsonMapper.readValue(result.getResponse().getContentAsString(), DebtPositionDTO.class);
    assertEquals(buildDebtPositionDTO(), resultResponse);
  }

  @Test
  void givenNoWorkflowIdWhenNotifyReportedTransferIdThenOk() throws Exception {
    Long transferId = 1L;
    TransferReportedRequest request = new TransferReportedRequest("IUF");

    when(debtPositionHierarchyStatusAlignerService.notifyReportedTransferId(transferId, request, accessToken))
      .thenReturn(Pair.of(buildDebtPositionDTO(), null));

    MvcResult result = mockMvc.perform(
        put("/transfers/1/reported")
          .contentType(MediaType.APPLICATION_JSON_VALUE)
          .content(jsonMapper.writeValueAsString(request)))
      .andExpect(status().isOk())
      .andReturn();

    DebtPositionDTO resultResponse = jsonMapper.readValue(result.getResponse().getContentAsString(), DebtPositionDTO.class);
    assertEquals(buildDebtPositionDTO(), resultResponse);
  }


  @Test
  void whenValidateTaxonomyCategoryThenOk() throws Exception {
    when(taxonomyValidatorService.validateTaxonomyCategory(anyString(), anyString()))
      .thenReturn(true);

    MvcResult result = mockMvc.perform(
        get("/transfers/taxonomy-category/validate")
          .queryParam("taxonomyCategory", "CATEGORY")
          .queryParam("orgFiscalCode", "orgFiscalCode")
          .contentType(MediaType.APPLICATION_JSON_VALUE))
      .andExpect(status().isOk())
      .andReturn();

    Boolean resultResponse = jsonMapper.readValue(result.getResponse().getContentAsString(), Boolean.class);
    assertTrue(resultResponse);
  }

  @Test
  void whenVerifyPostalIbanThenOk() throws Exception {
    //given
    List<Long> installmentIds = List.of(1L,2L);
    PostalIbanVerifyResponse expectedResult  = new PostalIbanVerifyResponse();
    expectedResult.setInstallmentPostalIbanCheck(Map.of("1", false, "2", true));

    when(transferServiceMock.verifyPostalIban(installmentIds)).thenReturn(expectedResult);
    //when
    MvcResult result = mockMvc.perform(
        get("/transfers/postal-iban/verify")
          .queryParam("installmentIds", "1,2")
          .contentType(MediaType.APPLICATION_JSON_VALUE))
      .andExpect(status().isOk())
      .andReturn();

    //then
    PostalIbanVerifyResponse resultResponse = jsonMapper.readValue(result.getResponse().getContentAsString(), PostalIbanVerifyResponse.class);
    assertEquals(expectedResult, resultResponse);
  }
}

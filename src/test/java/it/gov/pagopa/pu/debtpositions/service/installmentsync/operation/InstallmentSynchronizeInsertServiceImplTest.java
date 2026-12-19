package it.gov.pagopa.pu.debtpositions.service.installmentsync.operation;

import it.gov.pagopa.pu.debtpositions.dto.WfExecutionParameters;
import it.gov.pagopa.pu.debtpositions.dto.generated.*;
import it.gov.pagopa.pu.debtpositions.exception.common.ConflictException;
import it.gov.pagopa.pu.debtpositions.service.create.debtposition.DebtPositionCreationService;
import it.gov.pagopa.pu.debtpositions.service.installmentsync.apply.InstallmentSynchronizeApplierService;
import it.gov.pagopa.pu.debtpositions.service.update.DebtPositionAddInstallmentService;
import it.gov.pagopa.pu.debtpositions.utils.ErrorCodeConstants;
import it.gov.pagopa.pu.workflowhub.dto.generated.WorkflowCreatedDTO;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static it.gov.pagopa.pu.debtpositions.utils.faker.DebtPositionFaker.buildDebtPositionDTO;
import static it.gov.pagopa.pu.debtpositions.utils.faker.DebtPositionFaker.buildSyncDebtPositionDTO;
import static it.gov.pagopa.pu.debtpositions.utils.faker.InstallmentFaker.buildSyncInstallmentDTO;
import static it.gov.pagopa.pu.debtpositions.utils.faker.InstallmentSynchronizeFaker.buildInstallmentSynchronizeDTO;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InstallmentSynchronizeInsertServiceImplTest {

  @Mock
  private InstallmentSynchronizeApplierService installmentSynchronizeApplierServiceMock;
  @Mock
  private DebtPositionCreationService debtPositionCreationServiceMock;
  @Mock
  private DebtPositionAddInstallmentService debtPositionAddInstallmentServiceMock;

  private InstallmentSynchronizeInsertService installmentSynchronizeInsertService;

  @BeforeEach
  void setUp() {
    installmentSynchronizeInsertService = new InstallmentSynchronizeInsertService(installmentSynchronizeApplierServiceMock,
      debtPositionCreationServiceMock, debtPositionAddInstallmentServiceMock);
  }

  @AfterEach
  void verifyNoMoreInteractions() {
    Mockito.verifyNoMoreInteractions(
      installmentSynchronizeApplierServiceMock,
      debtPositionCreationServiceMock,
      debtPositionAddInstallmentServiceMock);
  }

  @Test
  void testInstallmentSyncAddOneInstallment() {
    WfExecutionParameters wfExecutionParameters = new WfExecutionParameters();
    String accessToken = "accessToken";
    String operatorExternalUserId = "operatorExternalUserId";
    WorkflowCreatedDTO expectedResult = new WorkflowCreatedDTO("workflowId", "runId");
    DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();
    InstallmentSynchronizeDTO installmentSynchronizeDTO = buildInstallmentSynchronizeDTO();
    installmentSynchronizeDTO.setNumberBeneficiary(getExpectedNumberBeneficiary(installmentSynchronizeDTO));
    installmentSynchronizeDTO.setIud("IUD_NEW");

    InstallmentDTO newInstallmentDTO = buildSyncInstallmentDTO();

    when(installmentSynchronizeApplierServiceMock.apply(installmentSynchronizeDTO, debtPositionDTO,
        debtPositionDTO.getPaymentOptions().getFirst(), null, accessToken))
      .thenReturn(Pair.of(debtPositionDTO, newInstallmentDTO));

    when(debtPositionAddInstallmentServiceMock.addInstallment(debtPositionDTO, List.of(newInstallmentDTO), wfExecutionParameters, accessToken, operatorExternalUserId))
      .thenReturn(expectedResult);

    WorkflowCreatedDTO result = installmentSynchronizeInsertService.syncInstallment(installmentSynchronizeDTO, debtPositionDTO, wfExecutionParameters, accessToken, operatorExternalUserId);

    assertSame(expectedResult, result);
  }

  @Test
  void testInstallmentSyncAddOneAlreadyElaboratedInstallment() {
    WfExecutionParameters wfExecutionParameters = new WfExecutionParameters();
    String accessToken = "accessToken";
    String operatorExternalUserId = "operatorExternalUserId";
    DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();
    InstallmentSynchronizeDTO installmentSynchronizeDTO = buildInstallmentSynchronizeDTO();
    installmentSynchronizeDTO.setIngestionFlowFileLineNumber(100L);

    WorkflowCreatedDTO result = installmentSynchronizeInsertService.syncInstallment(installmentSynchronizeDTO, debtPositionDTO, wfExecutionParameters, accessToken, operatorExternalUserId);

    assertNull(result);
  }

  @Test
  void testInstallmentSyncCreateDebtPositionInstallment() {
    WfExecutionParameters wfExecutionParameters = new WfExecutionParameters();
    String accessToken = "accessToken";
    String operatorExternalUserId = "operatorExternalUserId";
    WorkflowCreatedDTO expectedResult = new WorkflowCreatedDTO("workflowId", "runId");

    InstallmentSynchronizeDTO installmentSynchronizeDTO = buildInstallmentSynchronizeDTO();
    installmentSynchronizeDTO.setNumberBeneficiary(getExpectedNumberBeneficiary(installmentSynchronizeDTO));
    DebtPositionDTO newDebtPositionDTO = buildSyncDebtPositionDTO();
    newDebtPositionDTO.getPaymentOptions().getFirst().getInstallments().getFirst().setStatus(InstallmentStatus.CANCELLED);
    newDebtPositionDTO.getPaymentOptions().getFirst().getInstallments().getFirst().setIngestionFlowFileLineNumber(32L);

    when(installmentSynchronizeApplierServiceMock.apply(installmentSynchronizeDTO, newDebtPositionDTO,
        newDebtPositionDTO.getPaymentOptions().getFirst(), newDebtPositionDTO.getPaymentOptions().getFirst().getInstallments().getFirst(), accessToken))
      .thenReturn(Pair.of(newDebtPositionDTO, newDebtPositionDTO.getPaymentOptions().getFirst().getInstallments().getFirst()));

    when(debtPositionCreationServiceMock.createDebtPosition(newDebtPositionDTO, wfExecutionParameters, accessToken, operatorExternalUserId))
      .thenReturn(expectedResult);

    WorkflowCreatedDTO result = installmentSynchronizeInsertService.syncInstallment(installmentSynchronizeDTO, newDebtPositionDTO, wfExecutionParameters, accessToken, operatorExternalUserId);

    assertSame(expectedResult, result);
  }

  @Test
  void testInstallmentSyncDPStatusNotAllowedInstallment() {
    WfExecutionParameters wfExecutionParameters = new WfExecutionParameters();
    String accessToken = "accessToken";
    String operatorExternalUserId = "operatorExternalUserId";

    DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();
    debtPositionDTO.setStatus(DebtPositionStatus.PAID);
    InstallmentSynchronizeDTO installmentSynchronizeDTO = buildInstallmentSynchronizeDTO();

    ConflictException conflictException = assertThrows(ConflictException.class, () ->
      installmentSynchronizeInsertService.syncInstallment(installmentSynchronizeDTO, debtPositionDTO, wfExecutionParameters, accessToken, operatorExternalUserId));
    assertEquals("INVALID_DEBT_POSITION_STATUS",conflictException.getCode());
    assertEquals("The installment cannot be created because the debt position with iupd IUPD_ORG is not in an allowed status: PAID", conflictException.getMessage());
  }

  @Test
  void testDPToSyncAndIsNotDPToSyncAllowedInstallment() {
    WfExecutionParameters wfExecutionParameters = new WfExecutionParameters();
    String accessToken = "accessToken";
    String operatorExternalUserId = "operatorExternalUserId";

    DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();
    debtPositionDTO.setStatus(DebtPositionStatus.TO_SYNC);
    InstallmentSynchronizeDTO installmentSynchronizeDTO = buildInstallmentSynchronizeDTO();
    installmentSynchronizeDTO.setIngestionFlowFileId(5L);

    ConflictException conflictException = assertThrows(ConflictException.class, () ->
      installmentSynchronizeInsertService.syncInstallment(installmentSynchronizeDTO, debtPositionDTO, wfExecutionParameters, accessToken, operatorExternalUserId));
    assertEquals("INVALID_DEBT_POSITION_STATUS",conflictException.getCode());
    assertEquals("The installment cannot be created because the debt position with iupd IUPD_ORG is in TO_SYNC status for a previous synchronization", conflictException.getMessage());
  }

  @Test
  void testPOToSyncAndIsNotDPToSyncAllowedInstallment() {
    WfExecutionParameters wfExecutionParameters = new WfExecutionParameters();
    String accessToken = "accessToken";
    String operatorExternalUserId = "operatorExternalUserId";

    DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();
    debtPositionDTO.setStatus(DebtPositionStatus.UNPAID);
    debtPositionDTO.getPaymentOptions().getFirst().setStatus(PaymentOptionStatus.TO_SYNC);
    InstallmentSynchronizeDTO installmentSynchronizeDTO = buildInstallmentSynchronizeDTO();
    installmentSynchronizeDTO.setIngestionFlowFileId(5L);

    ConflictException conflictException = assertThrows(ConflictException.class, () ->
      installmentSynchronizeInsertService.syncInstallment(installmentSynchronizeDTO, debtPositionDTO, wfExecutionParameters, accessToken, operatorExternalUserId));
    assertEquals("INVALID_PAYMENT_OPTION_STATUS",conflictException.getCode());
    assertEquals("The installment cannot be created because the payment option with index 1 is in TO_SYNC status for a previous synchronization", conflictException.getMessage());
  }

  @Test
  void testInstallmentSyncPOStatusNotAllowedInstallment() {
    WfExecutionParameters wfExecutionParameters = new WfExecutionParameters();
    String accessToken = "accessToken";
    String operatorExternalUserId = "operatorExternalUserId";

    DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();
    debtPositionDTO.getPaymentOptions().getFirst().setStatus(PaymentOptionStatus.PAID);
    InstallmentSynchronizeDTO installmentSynchronizeDTO = buildInstallmentSynchronizeDTO();

    ConflictException conflictException = assertThrows(ConflictException.class, () ->
      installmentSynchronizeInsertService.syncInstallment(installmentSynchronizeDTO, debtPositionDTO, wfExecutionParameters, accessToken, operatorExternalUserId));
    assertEquals("INVALID_PAYMENT_OPTION_STATUS",conflictException.getCode());
    assertEquals("The installment cannot be created because the payment option with index 1 is not in an allowed status: PAID", conflictException.getMessage());
  }


  @Test
  void testInstallmentSyncInstallmentStatusNotAllowedInstallment() {
    WfExecutionParameters wfExecutionParameters = new WfExecutionParameters();
    String accessToken = "accessToken";
    String operatorExternalUserId = "operatorExternalUserId";

    DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();
    debtPositionDTO.getPaymentOptions().getFirst().getInstallments().getFirst().setStatus(InstallmentStatus.PAID);
    InstallmentSynchronizeDTO installmentSynchronizeDTO = buildInstallmentSynchronizeDTO();

    ConflictException conflictException = assertThrows(ConflictException.class, () ->
      installmentSynchronizeInsertService.syncInstallment(installmentSynchronizeDTO, debtPositionDTO, wfExecutionParameters, accessToken, operatorExternalUserId));
    assertEquals("INVALID_INSTALLMENT_STATUS",conflictException.getCode());
    assertEquals("The installment with iud iud cannot be created because it already exists in a not modifiable status: PAID", conflictException.getMessage());
  }

  @Test
  void givenPartiallyPaidStatusAndNewPOWhenSyncInstallmentThenConflictErrorException() {
    WfExecutionParameters wfExecutionParameters = new WfExecutionParameters();
    String accessToken = "accessToken";
    String operatorExternalUserId = "operatorExternalUserId";

    DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();
    debtPositionDTO.setStatus(DebtPositionStatus.PARTIALLY_PAID);
    InstallmentSynchronizeDTO installmentSynchronizeDTO = buildInstallmentSynchronizeDTO();
    installmentSynchronizeDTO.setPaymentOptionIndex(99);

    ConflictException conflictException = assertThrows(ConflictException.class, () ->
      installmentSynchronizeInsertService.syncInstallment(installmentSynchronizeDTO, debtPositionDTO, wfExecutionParameters, accessToken, operatorExternalUserId));
    assertEquals(ErrorCodeConstants.ERROR_CODE_INVALID_DEBT_POSITION_STATUS,conflictException.getCode());
    assertEquals("The installment and its payment option cannot be created because the debt position with iupd "+debtPositionDTO.getIupdOrg()+" is in PARTIALLY_PAID status", conflictException.getMessage());
  }

  @Test
  void givenNewPOAndUnpaidDPStatusWhenSyncInstallmentThenOk() {
    WfExecutionParameters wfExecutionParameters = new WfExecutionParameters();
    String accessToken = "accessToken";
    String operatorExternalUserId = "operatorExternalUserId";

    DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();
    InstallmentSynchronizeDTO installmentSynchronizeDTO = buildInstallmentSynchronizeDTO();
    installmentSynchronizeDTO.setNumberBeneficiary(getExpectedNumberBeneficiary(installmentSynchronizeDTO));
    installmentSynchronizeDTO.setPaymentOptionIndex(99);
    InstallmentDTO newInstallmentDTO = buildSyncInstallmentDTO();
    WorkflowCreatedDTO expectedResult = new WorkflowCreatedDTO("workflowId", "runId");

    when(installmentSynchronizeApplierServiceMock.apply(installmentSynchronizeDTO, debtPositionDTO,
        null, null, accessToken))
      .thenReturn(Pair.of(debtPositionDTO, newInstallmentDTO));

    when(debtPositionAddInstallmentServiceMock.addInstallment(debtPositionDTO, List.of(newInstallmentDTO), wfExecutionParameters, accessToken, operatorExternalUserId))
      .thenReturn(expectedResult);

    WorkflowCreatedDTO result = installmentSynchronizeInsertService.syncInstallment(installmentSynchronizeDTO, debtPositionDTO, wfExecutionParameters, accessToken, operatorExternalUserId);

    assertSame(expectedResult, result);
  }

  @Test
  void givenNewPOAndNoDPWhenSyncInstallmentThenOk() {
    WfExecutionParameters wfExecutionParameters = new WfExecutionParameters();
    String accessToken = "accessToken";
    String operatorExternalUserId = "operatorExternalUserId";

    DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();
    InstallmentSynchronizeDTO installmentSynchronizeDTO = buildInstallmentSynchronizeDTO();
    installmentSynchronizeDTO.setNumberBeneficiary(getExpectedNumberBeneficiary(installmentSynchronizeDTO));
    installmentSynchronizeDTO.setPaymentOptionIndex(99);
    InstallmentDTO newInstallmentDTO = buildSyncInstallmentDTO();
    WorkflowCreatedDTO expectedResult = new WorkflowCreatedDTO("workflowId", "runId");

    when(installmentSynchronizeApplierServiceMock.apply(installmentSynchronizeDTO, null,
        null, null, accessToken))
      .thenReturn(Pair.of(debtPositionDTO, newInstallmentDTO));

    when(debtPositionAddInstallmentServiceMock.addInstallment(debtPositionDTO, List.of(newInstallmentDTO), wfExecutionParameters, accessToken, operatorExternalUserId))
      .thenReturn(expectedResult);

    WorkflowCreatedDTO result = installmentSynchronizeInsertService.syncInstallment(installmentSynchronizeDTO, null, wfExecutionParameters, accessToken, operatorExternalUserId);

    assertSame(expectedResult, result);
  }


  @Test
  void givenInvalidNumberBeneficiaryWhenSyncInstallmentThenConflictException() {
    WfExecutionParameters wfExecutionParameters = new WfExecutionParameters();
    String accessToken = "accessToken";
    String operatorExternalUserId = "operatorExternalUserId";

    DebtPositionDTO debtPositionDTO = buildDebtPositionDTO();
    InstallmentSynchronizeDTO installmentSynchronizeDTO = buildInstallmentSynchronizeDTO();
    installmentSynchronizeDTO.setIud("IUD_NEW");

    installmentSynchronizeDTO.setAdditionalTransfers(List.of(TransferSynchronizeDTO.builder().transferIndex(1).build()));
    installmentSynchronizeDTO.setNumberBeneficiary(2);

    ConflictException conflictException = assertThrows(ConflictException.class, () ->
      installmentSynchronizeInsertService.syncInstallment(installmentSynchronizeDTO, debtPositionDTO, wfExecutionParameters, accessToken, operatorExternalUserId));

    assertEquals(ErrorCodeConstants.ERROR_CODE_INVALID_INSTALLMENT_NUMBER_BENEFICIARY_MISMATCH, conflictException.getCode());
    assertEquals("The number of beneficiary for installment with iud IUD_NEW does not match with the size of the list", conflictException.getMessage());
  }


  private int getExpectedNumberBeneficiary(InstallmentSynchronizeDTO dto) {
    List<TransferSynchronizeDTO> additionalTransfers = dto.getAdditionalTransfers();
    boolean hasFirstTransfer = additionalTransfers.stream()
      .anyMatch(t -> t.getTransferIndex() == 1);

    return additionalTransfers.size() + (hasFirstTransfer ? 0 : 1);
  }
}

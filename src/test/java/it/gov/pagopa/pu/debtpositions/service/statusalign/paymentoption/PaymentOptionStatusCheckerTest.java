package it.gov.pagopa.pu.debtpositions.service.statusalign.paymentoption;

import static it.gov.pagopa.pu.debtpositions.utils.faker.PaymentOptionFaker.buildPaymentOption;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentStatus;
import it.gov.pagopa.pu.debtpositions.dto.generated.PaymentOptionStatus;
import it.gov.pagopa.pu.debtpositions.exception.common.InvalidValueException;
import it.gov.pagopa.pu.debtpositions.model.InstallmentNoPII;
import it.gov.pagopa.pu.debtpositions.model.PaymentOption;
import it.gov.pagopa.pu.debtpositions.repository.PaymentOptionRepository;
import java.util.List;
import java.util.TreeSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentOptionStatusCheckerTest {

  @Mock
  private PaymentOptionRepository paymentOptionRepositoryMock;

  private PaymentOptionStatusChecker checker;

  @BeforeEach
  void setUp() {
    checker = new PaymentOptionStatusChecker(paymentOptionRepositoryMock);
  }

  @AfterEach
  void verifyNoMoreInteractions(){
    Mockito.verifyNoMoreInteractions(paymentOptionRepositoryMock);
  }

  /**
   * Test if the status is TO_SYNC when at least one Installment has status TO_SYNC.
   */
  @Test
  void testCalculateNewStatus_ToSync() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.TO_SYNC, InstallmentStatus.PAID);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.TO_SYNC, result);
  }

  /**
   * Test if the status is PARTIALLY_PAID when there is at least one PAID and one UNPAID installment.
   */
  @Test
  void testCalculateNewStatus_PartiallyPaid() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.PAID, InstallmentStatus.UNPAID);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.PARTIALLY_PAID, result);
  }

  /**
   * Test if the status is PARTIALLY_PAID when there is at least one PAID and one EXPIRED installment.
   */
  @Test
  void testCalculateNewStatus_PartiallyPaid2() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.PAID, InstallmentStatus.EXPIRED);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.PARTIALLY_PAID, result);
  }

  /**
   * Test if the status is PARTIALLY_PAID when there is at least one PAID and one EXPIRED installment.
   */
  @Test
  void testCalculateNewStatus_PartiallyPaid3() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.REPORTED, InstallmentStatus.EXPIRED);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.PARTIALLY_PAID, result);
  }

  /**
   * Test if the status is DRAFT when all installments are DRAFT.
   */
  @Test
  void testCalculateNewStatus_Draft() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.DRAFT, InstallmentStatus.DRAFT);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.DRAFT, result);
  }

  /**
   * Test if the status is UNPAID when all installments are UNPAID.
   */
  @Test
  void testCalculateNewStatus_Unpaid() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.UNPAID, InstallmentStatus.UNPAID);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.UNPAID, result);
  }

  /**
   * Test if the status is UNPAID when all installments are CANCELLED, with at least one UNPAID.
   */
  @Test
  void testCalculateNewStatus_Unpaid2() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.UNPAID, InstallmentStatus.CANCELLED, InstallmentStatus.EXPIRED);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.UNPAID, result);
  }

  /**
   * Test if the status is UNPAYABLE when all installments are UNPAYABLE.
   */
  @Test
  void testCalculateNewStatus_Unpayable() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.UNPAYABLE, InstallmentStatus.UNPAYABLE);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.UNPAYABLE, result);
  }

  /**
   * Test if the status is UNPAYABLE when all installments are CANCELLED, with at least one UNPAYABLE.
   */
  @Test
  void testCalculateNewStatus_Unpayable2() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.UNPAYABLE, InstallmentStatus.CANCELLED, InstallmentStatus.CANCELLED);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.UNPAYABLE, result);
  }

  /**
   * Test if the status is PAID when all installments are PAID.
   */
  @Test
  void testCalculateNewStatus_Paid() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.PAID, InstallmentStatus.PAID);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.PAID, result);
  }

  /**
   * Test if the status is PAID when at least one installment is PAID and the others are PAID or REPORTED.
   */
  @Test
  void testCalculateNewStatus_Paid2() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.REPORTED, InstallmentStatus.PAID);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.PAID, result);
  }

  /**
   * Test if the status is PAID when all installments are CANCELLED, with at least one PAID.
   */
  @Test
  void testCalculateNewStatus_Paid3() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.PAID, InstallmentStatus.CANCELLED, InstallmentStatus.INVALID);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.PAID, result);
  }

  /**
   * Test if the status is REPORTED when all installments are CANCELLED, with at least one REPORTED.
   */
  @Test
  void testCalculateNewStatus_Reported() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.REPORTED, InstallmentStatus.CANCELLED);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.REPORTED, result);
  }

  /**
   * Test if the status is REPORTED when all installments are REPORTED.
   */
  @Test
  void testCalculateNewStatus_Reported2() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.REPORTED, InstallmentStatus.REPORTED);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.REPORTED, result);
  }

  /**
   * Test if the status is INVALID when all installments are INVALID.
   */
  @Test
  void testCalculateNewStatus_Invalid() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.INVALID, InstallmentStatus.INVALID);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.INVALID, result);
  }

  /**
   * Test if the status is INVALID when all installments are CANCELLED, with at least one INVALID.
   */
  @Test
  void testCalculateNewStatus_Invalid2() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.INVALID, InstallmentStatus.CANCELLED);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.INVALID, result);
  }

  /**
   * Test if the status is CANCELLED when all installments are CANCELLED.
   */
  @Test
  void testCalculateNewStatus_Cancelled() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.CANCELLED, InstallmentStatus.CANCELLED);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.CANCELLED, result);
  }

  /**
   * Test if the status is EXPIRED when all installments are EXPIRED.
   */
  @Test
  void testCalculateNewStatus_Expired() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.EXPIRED, InstallmentStatus.EXPIRED);
    PaymentOptionStatus result = checker.calculateNewStatus(installmentStatusList);
    assertEquals(PaymentOptionStatus.EXPIRED, result);
  }

  /**
   * Test if an exception is thrown when the list of installments is empty.
   */
  @Test
  void testCalculateNewStatus_InvalidStatus() {
    List<InstallmentStatus> installmentStatusList = List.of();

    InvalidValueException exception = assertThrows(InvalidValueException.class, () -> checker.calculateNewStatus(installmentStatusList));

    assertEquals("UNDETERMINED_PAYMENT_OPTION_STATUS",exception.getCode());
    assertEquals("Unable to determine status for PaymentOption having installmentStatuses: []", exception.getMessage());
  }

  /**
   * Test if an exception is thrown when the list of installments contains an invalid combination of statuses,
   * including at least one INVALID, an unsupported status (e.g., DRAFT), and CANCELLED.
   */
  @Test
  void testCalculateNewStatus_InvalidStatus2() {
    List<InstallmentStatus> installmentStatusList = List.of(InstallmentStatus.INVALID, InstallmentStatus.DRAFT, InstallmentStatus.CANCELLED);
    PaymentOptionStatus[] unexpectedStatus = {null};

    InvalidValueException exception = assertThrows(InvalidValueException.class, () -> unexpectedStatus[0] = checker.calculateNewStatus(installmentStatusList), () -> "Unexpected status determined: " + unexpectedStatus[0]);

    assertEquals("UNDETERMINED_PAYMENT_OPTION_STATUS",exception.getCode());
    assertEquals("Unable to determine status for PaymentOption having installmentStatuses: [INVALID, DRAFT, CANCELLED]", exception.getMessage());
  }

  @Test
  void testGetChildStatuses() {
    PaymentOption paymentOption = new PaymentOption();
    InstallmentNoPII installmentNoPII1 = new InstallmentNoPII();
    installmentNoPII1.setInstallmentId(1L);
    installmentNoPII1.setStatus(InstallmentStatus.PAID);

    InstallmentNoPII installmentNoPII2 = new InstallmentNoPII();
    installmentNoPII2.setInstallmentId(2L);
    installmentNoPII2.setStatus(InstallmentStatus.UNPAID);

    paymentOption.setInstallments(new TreeSet<>(List.of(installmentNoPII1, installmentNoPII2)));

    List<InstallmentStatus> statuses = checker.getChildStatuses(paymentOption);

    assertEquals(2, statuses.size());
    assertEquals(InstallmentStatus.PAID, statuses.get(0));
    assertEquals(InstallmentStatus.UNPAID, statuses.get(1));
  }

  @Test
  void testSetStatus() {
    PaymentOption paymentOption = buildPaymentOption();
    PaymentOptionStatus newStatus = PaymentOptionStatus.PAID;

    checker.setStatus(paymentOption, newStatus);

    assertEquals(newStatus, paymentOption.getStatus());
  }

  @Test
  void testStoreStatus() {
    PaymentOption paymentOption = buildPaymentOption();
    PaymentOptionStatus newStatus = PaymentOptionStatus.PAID;

    Mockito.doNothing().when(paymentOptionRepositoryMock).updateStatus(10L, newStatus);

    Assertions.assertDoesNotThrow(() -> checker.storeStatus(paymentOption, newStatus));
  }
}

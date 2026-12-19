package it.gov.pagopa.pu.debtpositions.service.installmentsync.apply;

import it.gov.pagopa.pu.debtpositions.dto.generated.ErrorFieldDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentSynchronizeDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.PaymentOptionDTO;
import it.gov.pagopa.pu.debtpositions.exception.common.ConflictException;
import it.gov.pagopa.pu.debtpositions.utils.ErrorCodeConstants;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static it.gov.pagopa.pu.debtpositions.utils.Utilities.checkImmutableField;

@Service
public class InstallmentSynchronizePaymentOptionApplierService {

  public void merge(InstallmentSynchronizeDTO installmentSynchronizeDTO, PaymentOptionDTO paymentOptionDTO) {
    paymentOptionDTO.setDescription(installmentSynchronizeDTO.getPaymentOptionDescription());

    List<ErrorFieldDTO> modifiedFields = new ArrayList<>();
    checkImmutableField("paymentOptionIndex", installmentSynchronizeDTO.getPaymentOptionIndex(), Objects.requireNonNull(paymentOptionDTO.getPaymentOptionIndex()), modifiedFields);
    checkImmutableField("paymentOptionType", installmentSynchronizeDTO.getPaymentOptionType(), String.valueOf(paymentOptionDTO.getPaymentOptionType()), modifiedFields);

    if (!modifiedFields.isEmpty()) {
      throw new ConflictException(
        ErrorCodeConstants.ERROR_CODE_IMMUTABLE_FIELD,
        String.format("These fields for payment option with index %s of debt position with iupd %s are not mutable: %s", paymentOptionDTO.getPaymentOptionIndex(), installmentSynchronizeDTO.getIupdOrg(), modifiedFields.stream().map(ErrorFieldDTO::getField).toList()),
        modifiedFields);
    }
  }
}

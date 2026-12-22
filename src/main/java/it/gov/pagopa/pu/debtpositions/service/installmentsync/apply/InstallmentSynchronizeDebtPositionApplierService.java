package it.gov.pagopa.pu.debtpositions.service.installmentsync.apply;

import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.ErrorFieldDTO;
import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentSynchronizeDTO;
import it.gov.pagopa.pu.debtpositions.exception.common.ConflictException;
import it.gov.pagopa.pu.debtpositions.utils.ErrorCodeConstants;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static it.gov.pagopa.pu.debtpositions.utils.Utilities.checkImmutableField;

@Service
public class InstallmentSynchronizeDebtPositionApplierService {

  public void merge(InstallmentSynchronizeDTO installmentSynchronizeDTO, DebtPositionDTO debtPositionDTO, Long debtPositionTypeOrgId) {
    debtPositionDTO.setDescription(installmentSynchronizeDTO.getDescription());
    debtPositionDTO.setValidityDate(installmentSynchronizeDTO.getValidityDate());

    List<ErrorFieldDTO> modifiedFields = new ArrayList<>();
    checkImmutableField("debtPositionTypeOrgId", debtPositionTypeOrgId, debtPositionDTO.getDebtPositionTypeOrgId(), modifiedFields);
    checkImmutableField("multiDebtor", installmentSynchronizeDTO.getMultiDebtor(), debtPositionDTO.getMultiDebtor(), modifiedFields);
    checkImmutableField("flagPuPagoPaPayment", installmentSynchronizeDTO.getFlagPuPagoPaPayment(), debtPositionDTO.getFlagPuPagoPaPayment(), modifiedFields);

    if (!modifiedFields.isEmpty()) {
      throw new ConflictException(
        ErrorCodeConstants.ERROR_CODE_IMMUTABLE_FIELD,
        String.format("These fields for debt position with iupd %s are not mutable: %s", debtPositionDTO.getIupdOrg(), modifiedFields.stream().map(ErrorFieldDTO::getField).toList()),
        modifiedFields);
    }
  }
}

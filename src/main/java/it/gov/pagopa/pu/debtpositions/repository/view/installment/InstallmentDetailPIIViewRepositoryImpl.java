package it.gov.pagopa.pu.debtpositions.repository.view.installment;

import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentDetailDTO;
import it.gov.pagopa.pu.debtpositions.exception.common.NotFoundException;
import it.gov.pagopa.pu.debtpositions.mapper.pii.view.InstallmentDetailPIIViewMapper;
import it.gov.pagopa.pu.debtpositions.model.view.installment.InstallmentDetailNoPIIView;
import it.gov.pagopa.pu.debtpositions.utils.ErrorCodeConstants;
import org.springframework.stereotype.Service;

@Service
public class InstallmentDetailPIIViewRepositoryImpl implements InstallmentDetailPIIViewRepository {

  private final InstallmentDetailNoPIIViewRepository installmentDetailNoPIIViewRepository;
  private final InstallmentDetailPIIViewMapper installmentDetailPIIViewMapper;

  public InstallmentDetailPIIViewRepositoryImpl(
    InstallmentDetailNoPIIViewRepository installmentDetailNoPIIViewRepository,
    InstallmentDetailPIIViewMapper installmentDetailPIIViewMapper) {
    this.installmentDetailNoPIIViewRepository = installmentDetailNoPIIViewRepository;
    this.installmentDetailPIIViewMapper = installmentDetailPIIViewMapper;
  }

  @Override
  public InstallmentDetailDTO getInstallmentDetail(Long installmentId, String operatorExternalUserId) {
    InstallmentDetailNoPIIView installmentDetailNoPIIView = installmentDetailNoPIIViewRepository.findInstallmentDetailView(installmentId, operatorExternalUserId)
      .orElseThrow(() -> new NotFoundException(
        ErrorCodeConstants.ERROR_CODE_INSTALLMENT_NOT_FOUND,
        "InstallmentDetailNoPIIView having installmentId %d and operatorExternalUserId %s not found".formatted(
          installmentId, operatorExternalUserId)));
    return installmentDetailPIIViewMapper.map(installmentDetailNoPIIView);
  }

}

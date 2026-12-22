package it.gov.pagopa.pu.debtpositions.mapper.pii.view;

import it.gov.pagopa.pu.common.pii.mapper.Base2PIIMapperTest;
import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentDetailDTO;
import it.gov.pagopa.pu.debtpositions.dto.pii.InstallmentPIIDTO;
import it.gov.pagopa.pu.debtpositions.dto.pii.ReceiptPIIDTO;
import it.gov.pagopa.pu.debtpositions.model.view.installment.InstallmentDetailNoPIIView;
import it.gov.pagopa.pu.debtpositions.utils.TestUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InstallmentDetailPIIViewMapperTest extends Base2PIIMapperTest<InstallmentDetailDTO, InstallmentDetailNoPIIView, InstallmentPIIDTO, ReceiptPIIDTO> {

  @InjectMocks
  private InstallmentDetailPIIViewMapper mapper;

  @Override
  protected InstallmentDetailPIIViewMapper getMapper() {
    return mapper;
  }

  @Test
  void givenValidInstallmentNoPIIWhenMapToInstallmentDTOThenReturnInstallmentDTO() {
    InstallmentDetailNoPIIView installmentDetailNoPIIView = podamFactory.manufacturePojo(InstallmentDetailNoPIIView.class);
    InstallmentPIIDTO installmentPIIDTO = podamFactory.manufacturePojo(InstallmentPIIDTO.class);
    ReceiptPIIDTO receiptPIIDTO = podamFactory.manufacturePojo(ReceiptPIIDTO.class);
    Mockito.when(personalDataServiceMock.get(installmentDetailNoPIIView.getPersonalDataId(), InstallmentPIIDTO.class)).thenReturn(installmentPIIDTO);
    Mockito.when(personalDataServiceMock.get(installmentDetailNoPIIView.getReceiptPersonalDataId(), ReceiptPIIDTO.class)).thenReturn(receiptPIIDTO);
    InstallmentDetailDTO response = mapper.map(installmentDetailNoPIIView);

    Assertions.assertNotNull(response);
    TestUtils.reflectionEqualsByName(installmentDetailNoPIIView, response);
    TestUtils.checkNotNullFields(response);
    Assertions.assertEquals(installmentPIIDTO.getOriginalRemittanceInformation(),response.getOriginalRemittanceInformation());
  }

  @Test
  void givenNoPayerWhenMapToInstallmentDTOThenReturnInstallmentDTOWithNoPayer() {
    InstallmentDetailNoPIIView installmentDetailNoPIIView = podamFactory.manufacturePojo(InstallmentDetailNoPIIView.class);
    InstallmentPIIDTO installmentPIIDTO = podamFactory.manufacturePojo(InstallmentPIIDTO.class);
    ReceiptPIIDTO receiptPIIDTO = podamFactory.manufacturePojo(ReceiptPIIDTO.class);

    receiptPIIDTO.setPayer(null);

    Mockito.when(personalDataServiceMock.get(installmentDetailNoPIIView.getPersonalDataId(), InstallmentPIIDTO.class)).thenReturn(installmentPIIDTO);
    Mockito.when(personalDataServiceMock.get(installmentDetailNoPIIView.getReceiptPersonalDataId(), ReceiptPIIDTO.class)).thenReturn(receiptPIIDTO);

    InstallmentDetailDTO response = mapper.map(installmentDetailNoPIIView);

    Assertions.assertNotNull(response);
    TestUtils.reflectionEqualsByName(installmentDetailNoPIIView, response);
    TestUtils.checkNotNullFields(response, "payer");
    Assertions.assertEquals(installmentPIIDTO.getOriginalRemittanceInformation(),response.getOriginalRemittanceInformation());
  }
}

package it.gov.pagopa.pu.debtpositions.mapper.pii;

import it.gov.pagopa.pu.common.pii.citizen.service.DataCipherService;
import it.gov.pagopa.pu.common.pii.mapper.BasePIIMapperTest;
import it.gov.pagopa.pu.debtpositions.dto.generated.InstallmentDTO;
import it.gov.pagopa.pu.debtpositions.dto.pii.InstallmentPIIDTO;
import it.gov.pagopa.pu.debtpositions.mapper.TransferMapper;
import it.gov.pagopa.pu.debtpositions.model.InstallmentNoPII;
import it.gov.pagopa.pu.debtpositions.utils.TestUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.util.Pair;

import static it.gov.pagopa.pu.debtpositions.utils.TestUtils.checkNotNullFields;
import static it.gov.pagopa.pu.debtpositions.utils.TestUtils.reflectionEqualsByName;
import static it.gov.pagopa.pu.debtpositions.utils.faker.InstallmentFaker.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class InstallmentPIIMapperTest extends BasePIIMapperTest<InstallmentDTO, InstallmentNoPII, InstallmentPIIDTO> {

  @Mock
  private DataCipherService dataCipherServiceMock;

  private InstallmentPIIMapper mapper;

  @BeforeEach
  void init() {
    mapper = new InstallmentPIIMapper(dataCipherServiceMock, personalDataServiceMock, new TransferMapper());
  }

  @AfterEach
  void verifyNotMoreInvocation() {
    Mockito.verifyNoMoreInteractions(
      dataCipherServiceMock
    );
  }

  @Override
  protected InstallmentPIIMapper getMapper() {
    return mapper;
  }

  //region map(it.gov.pagopa.pu.debtpositions.dto.Installment)

  @Test
  void testMap() {
    InstallmentNoPII installmentNoPIIExpected = buildInstallmentNoPII();
    InstallmentPIIDTO installmentPIIDTOExpected = buildInstallmentPIIDTO();

    InstallmentDTO installment = buildInstallmentDTO();
    installment.setNoPII(installmentNoPIIExpected);
    byte[] expectedHashedCF = {};
    Mockito.when(dataCipherServiceMock.hash(installment.getDebtor().getFiscalCode())).thenReturn(expectedHashedCF);

    Pair<InstallmentNoPII, InstallmentPIIDTO> result = mapper.map(installment);

    reflectionEqualsByName(installmentNoPIIExpected, result.getFirst());
    reflectionEqualsByName(installmentPIIDTOExpected, result.getSecond());
    checkNotNullFields(result.getFirst(), "personalDataId", "debtorFiscalCodeHash");
    checkNotNullFields(result.getSecond());
  }

  @Test
  void testMapWithNoPIINotNull() {
    InstallmentNoPII installmentNoPIIExpected = buildInstallmentNoPII();
    InstallmentPIIDTO installmentPIIDTOExpected = buildInstallmentPIIDTO();

    InstallmentDTO installment = buildInstallmentDTO();
    installment.setNoPII(installmentNoPIIExpected);
    byte[] expectedHashedCF = {};
    Mockito.when(dataCipherServiceMock.hash(installment.getDebtor().getFiscalCode())).thenReturn(expectedHashedCF);

    Pair<InstallmentNoPII, InstallmentPIIDTO> result = mapper.map(installment);

    assertEquals(installmentNoPIIExpected, result.getFirst());
    assertEquals(installmentPIIDTOExpected, result.getSecond());
    checkNotNullFields(result.getFirst(), "transfers", "personalDataId", "debtorFiscalCodeHash");
    checkNotNullFields(result.getSecond());
  }

  //endregion

  //region map(it.gov.pagopa.pu.debtpositions.model.InstallmentNoPII)
  @Test
  void testMapInstallmentNoPII() {
    //given
    InstallmentNoPII installmentNoPII = buildInstallmentNoPII();
    installmentNoPII.getSyncStatus().setSyncError("DUMMY");
    InstallmentPIIDTO installmentPIIDTO = buildInstallmentPIIDTO();
    Mockito.when(personalDataServiceMock.get(installmentNoPII.getPersonalDataId(), InstallmentPIIDTO.class)).thenReturn(installmentPIIDTO);

    //when
    InstallmentDTO result = mapper.map(installmentNoPII);
    //then
    TestUtils.checkNotNullFields(result);
    TestUtils.checkNotNullFields(result.getSyncStatus());
    assertEquals(installmentPIIDTO.getOriginalRemittanceInformation(),result.getOriginalRemittanceInformation());
    Mockito.verify(personalDataServiceMock, Mockito.times(1)).get(installmentNoPII.getPersonalDataId(), InstallmentPIIDTO.class);
  }
  //endregion

  @Test
  void testMapInstallmentWithNullSyncStatus() {
    InstallmentNoPII installmentNoPIIExpected = buildInstallmentNoPII();
    InstallmentPIIDTO installmentPIIDTOExpected = buildInstallmentPIIDTO();
    installmentNoPIIExpected.setSyncStatus(null);

    InstallmentDTO installment = buildInstallmentDTO();
    installment.setNoPII(installmentNoPIIExpected);
    installment.setSyncStatus(null);
    byte[] expectedHashedCF = {};
    Mockito.when(dataCipherServiceMock.hash(installment.getDebtor().getFiscalCode())).thenReturn(expectedHashedCF);

    Pair<InstallmentNoPII, InstallmentPIIDTO> result = mapper.map(installment);

    reflectionEqualsByName(installmentNoPIIExpected, result.getFirst());
    reflectionEqualsByName(installmentPIIDTOExpected, result.getSecond());
    checkNotNullFields(result.getFirst(), "personalDataId",
      "debtorFiscalCodeHash", "syncStatus");
    checkNotNullFields(result.getSecond());
  }

  @Test
  void testMapInstallmentNoPIIWithNullSyncStatus() {
    //given
    InstallmentNoPII installmentNoPII = buildInstallmentNoPII();
    installmentNoPII.setSyncStatus(null);
    InstallmentPIIDTO installmentPIIDTO = buildInstallmentPIIDTO();
    Mockito.when(personalDataServiceMock.get(installmentNoPII.getPersonalDataId(), InstallmentPIIDTO.class)).thenReturn(installmentPIIDTO);

    //when
    InstallmentDTO result = mapper.map(installmentNoPII);
    //then
    TestUtils.checkNotNullFields(result, "syncStatus");
    Mockito.verify(personalDataServiceMock, Mockito.times(1)).get(installmentNoPII.getPersonalDataId(), InstallmentPIIDTO.class);
  }
}

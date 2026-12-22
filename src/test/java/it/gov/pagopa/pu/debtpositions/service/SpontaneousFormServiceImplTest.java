package it.gov.pagopa.pu.debtpositions.service;

import it.gov.pagopa.pu.debtpositions.exception.common.ConflictException;
import it.gov.pagopa.pu.debtpositions.exception.common.InvalidValueException;
import it.gov.pagopa.pu.debtpositions.exception.common.NotFoundException;
import it.gov.pagopa.pu.debtpositions.dto.spontaneous.SpontaneousFormStructure;
import it.gov.pagopa.pu.debtpositions.model.SpontaneousForm;
import it.gov.pagopa.pu.debtpositions.repository.DebtPositionTypeOrgRepository;
import it.gov.pagopa.pu.debtpositions.repository.SpontaneousFormRepository;
import it.gov.pagopa.pu.debtpositions.utils.TestUtils;
import it.gov.pagopa.pu.debtpositions.utils.ErrorCodeConstants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.co.jemos.podam.api.PodamFactory;

import java.util.Optional;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpontaneousFormServiceImplTest {
  private final PodamFactory podamFactory = TestUtils.getPodamFactory();
  @Mock
  private SpontaneousFormRepository spontaneousFormRepositoryMock;
  @Mock
  private DebtPositionTypeOrgRepository debtPositionTypeOrgRepositoryMock;
  private SpontaneousFormService spontaneousFormService;

  @BeforeEach
  void setUp() {
    spontaneousFormService = new SpontaneousFormServiceImpl(
        spontaneousFormRepositoryMock,
        debtPositionTypeOrgRepositoryMock
    );
  }

  @AfterEach
  void verifyNoMoreInteractions(){
    Mockito.verifyNoMoreInteractions(
        spontaneousFormRepositoryMock,
        debtPositionTypeOrgRepositoryMock);
  }

  @Test
  void whenCreateSpontaneousFormThenOk() {
    SpontaneousForm spontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);
    spontaneousForm.setSpontaneousFormId(null);

    when(spontaneousFormRepositoryMock.findByOrganizationIdAndCode(spontaneousForm.getOrganizationId(),spontaneousForm.getCode())).thenReturn(Optional.empty());
    when(spontaneousFormRepositoryMock.save(spontaneousForm)).thenReturn(spontaneousForm);

    SpontaneousForm response = spontaneousFormService.createSpontaneousForm(spontaneousForm);

    Assertions.assertNotNull(response);
    Assertions.assertEquals(spontaneousForm, response);
  }

  @Test
  void givenExistingSpontaneousFormWithMatchingOrganizationIdAndCodeWhenCreateSpontaneousFormThenConflictErrorException() {
    SpontaneousForm spontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);
    spontaneousForm.setSpontaneousFormId(null);

    when(spontaneousFormRepositoryMock.findByOrganizationIdAndCode(spontaneousForm.getOrganizationId(),spontaneousForm.getCode())).thenReturn(Optional.of(spontaneousForm));

    Assertions.assertThrows(ConflictException.class,()-> spontaneousFormService.createSpontaneousForm(spontaneousForm));
  }

  @Test
  void givenSpontaneousFormIdNotNullWhenCreateSpontaneousFormThenInvalidValueException() {
    SpontaneousForm spontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);

    Assertions.assertThrows(InvalidValueException.class,()-> spontaneousFormService.createSpontaneousForm(spontaneousForm));

    Mockito.verifyNoInteractions(spontaneousFormRepositoryMock);
  }

  @Test
  void whenDeleteSpontaneousFormThenOk() {
    SpontaneousForm spontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);
    Long spontaneousFormId = spontaneousForm.getSpontaneousFormId();

    when(spontaneousFormRepositoryMock.findById(spontaneousFormId)).thenReturn(Optional.of(spontaneousForm));
    when(debtPositionTypeOrgRepositoryMock.countBySpontaneousFormId(spontaneousFormId)).thenReturn(0L);
    Mockito.doNothing().when(spontaneousFormRepositoryMock).delete(spontaneousForm);

    Assertions.assertDoesNotThrow(()->spontaneousFormService.deleteSpontaneousForm(spontaneousFormId));
  }

  @Test
  void givenReferencedSpontaneousFormWhenDeleteSpontaneousFormThenConflictErrorException() {
    SpontaneousForm spontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);
    Long spontaneousFormId = spontaneousForm.getSpontaneousFormId();

    when(spontaneousFormRepositoryMock.findById(spontaneousFormId)).thenReturn(Optional.of(spontaneousForm));
    when(debtPositionTypeOrgRepositoryMock.countBySpontaneousFormId(spontaneousFormId)).thenReturn(1L);

    Assertions.assertThrows(ConflictException.class, ()->spontaneousFormService.deleteSpontaneousForm(spontaneousFormId));
  }

  @Test
  void givenNoSpontaneousFormWhenDeleteSpontaneousFormThenNotFoundException() {
    Long spontaneousFormId = 1L;

    when(spontaneousFormRepositoryMock.findById(spontaneousFormId)).thenReturn(Optional.empty());

    Assertions.assertThrows(NotFoundException.class, ()->spontaneousFormService.deleteSpontaneousForm(spontaneousFormId));

    Mockito.verifyNoInteractions(debtPositionTypeOrgRepositoryMock);
  }

  @Test
  void whenUpdateSpontaneousFormThenOk() {
    SpontaneousForm spontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);

    when(spontaneousFormRepositoryMock.findById(spontaneousForm.getSpontaneousFormId())).thenReturn(Optional.of(spontaneousForm));
    when(spontaneousFormRepositoryMock.save(spontaneousForm)).thenReturn(spontaneousForm);

    SpontaneousForm response = spontaneousFormService.updateSpontaneousForm(spontaneousForm);

    Assertions.assertNotNull(response);
    Assertions.assertEquals(spontaneousForm, response);
  }

  @Test
  void givenNoSpontaneousFormWhenResolveOrCreateSpontaneousFormThenCreateIt() {
    SpontaneousForm spontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);
    spontaneousForm.setSpontaneousFormId(null);

    when(spontaneousFormRepositoryMock.findByOrganizationIdAndCode(spontaneousForm.getOrganizationId(), spontaneousForm.getCode()))
      .thenReturn(Optional.empty());
    when(spontaneousFormRepositoryMock.save(spontaneousForm)).thenReturn(spontaneousForm);

    SpontaneousForm result = spontaneousFormService.resolveOrCreateSpontaneousForm(spontaneousForm);

    Assertions.assertEquals(spontaneousForm, result);
  }

  @Test
  void givenExistingSpontaneousFormWithMatchingStructureWhenResolveOrCreateSpontaneousFormThenReturnIt() {
    Long organizationId = 1L;
    String code = "CODE";
    SpontaneousFormStructure structure = SpontaneousFormStructure.builder().amountFieldName("amount").build();
    SpontaneousForm existingSpontaneousForm = new SpontaneousForm();
    existingSpontaneousForm.setSpontaneousFormId(12L);
    existingSpontaneousForm.setOrganizationId(organizationId);
    existingSpontaneousForm.setCode(code);
    existingSpontaneousForm.setStructure(structure);

    when(spontaneousFormRepositoryMock.findByOrganizationIdAndCode(organizationId, code)).thenReturn(Optional.of(existingSpontaneousForm));

    SpontaneousForm result = spontaneousFormService.resolveOrCreateSpontaneousForm(
      SpontaneousForm.builder()
        .organizationId(organizationId)
        .code(code)
        .structure(structure)
        .build()
    );

    Assertions.assertEquals(existingSpontaneousForm, result);
  }

  @Test
  void givenExistingSpontaneousFormWithDifferentStructureWhenResolveOrCreateSpontaneousFormThenConflictException() {
    Long organizationId = 1L;
    String code = "CODE";
    SpontaneousForm existingSpontaneousForm = new SpontaneousForm();
    existingSpontaneousForm.setSpontaneousFormId(12L);
    existingSpontaneousForm.setOrganizationId(organizationId);
    existingSpontaneousForm.setCode(code);
    existingSpontaneousForm.setStructure(SpontaneousFormStructure.builder().amountFieldName("amount").build());
    SpontaneousFormStructure requestedStructure = SpontaneousFormStructure.builder().amountFieldName("differentAmount").build();
    SpontaneousForm spontaneousForm = SpontaneousForm.builder()
      .organizationId(organizationId)
      .code(code)
      .structure(requestedStructure)
      .build();

    when(spontaneousFormRepositoryMock.findByOrganizationIdAndCode(organizationId, code)).thenReturn(Optional.of(existingSpontaneousForm));

    ConflictException exception = Assertions.assertThrows(
      ConflictException.class,
      () -> spontaneousFormService.resolveOrCreateSpontaneousForm(spontaneousForm)
    );

    Assertions.assertEquals(ErrorCodeConstants.ERROR_CODE_SPONTANEOUS_FORM_STRUCTURE_MISMATCH, exception.getCode());
    Assertions.assertEquals("A Spontaneous Form with the same code already exists but its structure differs from the requested structure.", exception.getMessage());
  }

  @Test
  void givenUpdatedReadOnlyFieldWhenUpdateSpontaneousFormThenInvalidValueException() {
    SpontaneousForm spontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);
    SpontaneousForm updatedSpontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);
    updatedSpontaneousForm.setSpontaneousFormId(spontaneousForm.getSpontaneousFormId());
    updatedSpontaneousForm.setOrganizationId(spontaneousForm.getOrganizationId() + 1);
    updatedSpontaneousForm.setCode(spontaneousForm.getCode() + 1);

    when(spontaneousFormRepositoryMock.findById(updatedSpontaneousForm.getSpontaneousFormId())).thenReturn(Optional.of(spontaneousForm));

    Assertions.assertThrows(InvalidValueException.class, () -> spontaneousFormService.updateSpontaneousForm(updatedSpontaneousForm));
  }

  @Test
  void givenNoSpontaneousFormWhenUpdateSpontaneousFormThenNotFoundException() {
    SpontaneousForm spontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);

    when(spontaneousFormRepositoryMock.findById(spontaneousForm.getSpontaneousFormId())).thenReturn(Optional.empty());

    Assertions.assertThrows(NotFoundException.class, () -> spontaneousFormService.updateSpontaneousForm(spontaneousForm));
  }

  @Test
  void givenNullSpontaneousFormIdWhenUpdateSpontaneousFormThenInvalidValueException() {
    SpontaneousForm spontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);
    spontaneousForm.setSpontaneousFormId(null);

    Assertions.assertThrows(InvalidValueException.class, () -> spontaneousFormService.updateSpontaneousForm(spontaneousForm));

    Mockito.verifyNoInteractions(spontaneousFormRepositoryMock);
  }
}

package it.gov.pagopa.pu.debtpositions.controller;

import it.gov.pagopa.pu.debtpositions.model.SpontaneousForm;
import it.gov.pagopa.pu.debtpositions.service.SpontaneousFormService;
import it.gov.pagopa.pu.debtpositions.utils.TestUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import uk.co.jemos.podam.api.PodamFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpontaneousFormControllerTest {

  public static final PodamFactory podamFactory = TestUtils.getPodamFactory();
  @Mock
  private SpontaneousFormService spontaneousFormServiceMock;

  private SpontaneousFormController controller;

  @BeforeEach
  void setUp() {
    controller = new SpontaneousFormController(spontaneousFormServiceMock);
  }

  @AfterEach
  void verifyNoMoreInteractions() {
    Mockito.verifyNoMoreInteractions(spontaneousFormServiceMock);
  }

  @Test
  void whenCreateSpontaneousFormThenReturnCreated() {
    SpontaneousForm expectedResult = podamFactory.manufacturePojo(SpontaneousForm.class);

    when(spontaneousFormServiceMock.createSpontaneousForm(expectedResult))
        .thenReturn(expectedResult);

    ResponseEntity<SpontaneousForm> result = controller.createSpontaneousForm(expectedResult);

    assertNotNull(result);
    assertEquals(HttpStatus.CREATED, result.getStatusCode());
    assertEquals(expectedResult,result.getBody());
  }

  @Test
  void whenDeleteSpontaneousFormThenReturnOk() {
    Long spontaneousFormId = 1L;

    doNothing().when(spontaneousFormServiceMock).deleteSpontaneousForm(spontaneousFormId);

    ResponseEntity<Void> result = controller.deleteSpontaneousForm(spontaneousFormId);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
  }

  @Test
  void whenUpdateSpontaneousFormThenReturnOk() {
    SpontaneousForm spontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);

    when(spontaneousFormServiceMock.updateSpontaneousForm(spontaneousForm)).thenReturn(spontaneousForm);

    ResponseEntity<Void> result = controller.updateSpontaneousForm(spontaneousForm);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
  }

  @Test
  void whenMatchOrSaveSpontaneousFormThenReturnOk() {
    SpontaneousForm spontaneousForm = podamFactory.manufacturePojo(SpontaneousForm.class);

    when(spontaneousFormServiceMock.resolveOrCreateSpontaneousForm(spontaneousForm))
      .thenReturn(spontaneousForm);

    ResponseEntity<SpontaneousForm> result = controller.matchOrSaveSpontaneousForm(spontaneousForm);

    assertNotNull(result);
    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertEquals(spontaneousForm, result.getBody());
  }
}

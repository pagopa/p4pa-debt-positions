package it.gov.pagopa.pu.debtpositions.event.producer;

import it.gov.pagopa.pu.debtpositions.dto.generated.DebtPositionDTO;
import it.gov.pagopa.pu.debtpositions.event.producer.dto.PaymentEventDTO;
import it.gov.pagopa.pu.debtpositions.utils.UtilitiesTest;
import it.gov.pagopa.pu.debtpositions.utils.faker.DebtPositionFaker;
import it.gov.pagopa.pu.workflowhub.dto.generated.PaymentEventType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;

import java.time.Duration;
import java.time.OffsetDateTime;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PaymentsProducerServiceTest {

  @Mock
  private StreamBridge streamBridge;

  private PaymentsProducerService paymentsProducerService;

  @BeforeEach
  void setUp() {
    paymentsProducerService = new PaymentsProducerService(streamBridge);
  }

  @AfterEach
  void clear(){
    UtilitiesTest.clearTraceIdContext();
  }

  @Test
  void whenNotifyPaymentsEventThenSendMessage() {
    // Given
    DebtPositionDTO debtPosition = DebtPositionFaker.buildDebtPositionDTO();
    PaymentEventType eventType = PaymentEventType.RT_RECEIVED;
    String eventDescription = "EVENTDESCRIPTION";
    String traceId = "TRACEID";
    UtilitiesTest.setTraceId(traceId);

    // When
    paymentsProducerService.notifyPaymentsEvent(debtPosition, eventType, eventDescription);

    // Then
    verify(streamBridge, times(1)).send(
      Mockito.eq("paymentsProducer-out-0"),
      Mockito.any(),
      Mockito.<Message<?>>argThat(m -> {
        PaymentEventDTO payload = (PaymentEventDTO) m.getPayload();
        String eventIdPrefix = eventType.name() + debtPosition.getDebtPositionId();
        Assertions.assertEquals(eventIdPrefix, payload.getEventId().substring(0, eventIdPrefix.length()));
        Assertions.assertEquals(traceId, payload.getTraceId());
        Assertions.assertSame(debtPosition, payload.getPayload());
        Assertions.assertSame(eventType, payload.getEventType());
        Assertions.assertTrue(Duration.between(payload.getEventDateTime(), OffsetDateTime.now()).toSeconds() <=5);
        Assertions.assertSame(eventDescription, payload.getEventDescription());
        Assertions.assertEquals(String.valueOf(debtPosition.getOrganizationId()), m.getHeaders().get(KafkaHeaders.KEY));
        return true;
      }));
  }
}

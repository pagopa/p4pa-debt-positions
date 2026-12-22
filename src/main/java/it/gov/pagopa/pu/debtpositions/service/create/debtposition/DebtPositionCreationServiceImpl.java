package it.gov.pagopa.pu.debtpositions.service.create.debtposition;

import it.gov.pagopa.pu.debtpositions.connector.organization.service.BrokerService;
import it.gov.pagopa.pu.debtpositions.connector.organization.service.OrganizationService;
import it.gov.pagopa.pu.debtpositions.dto.WfExecutionParameters;
import it.gov.pagopa.pu.debtpositions.dto.generated.*;
import it.gov.pagopa.pu.debtpositions.exception.common.ConflictException;
import it.gov.pagopa.pu.debtpositions.exception.common.InvalidValueException;
import it.gov.pagopa.pu.debtpositions.exception.common.NotFoundException;
import it.gov.pagopa.pu.debtpositions.model.DebtPositionTypeOrg;
import it.gov.pagopa.pu.debtpositions.model.InstallmentSyncStatus;
import it.gov.pagopa.pu.debtpositions.repository.DebtPositionTypeOrgRepository;
import it.gov.pagopa.pu.debtpositions.repository.InstallmentNoPIIRepository;
import it.gov.pagopa.pu.debtpositions.service.AuthorizeOperatorOnDebtPositionTypeService;
import it.gov.pagopa.pu.debtpositions.service.BaseDebtPositionOperationService;
import it.gov.pagopa.pu.debtpositions.service.CategoryResolverService;
import it.gov.pagopa.pu.debtpositions.service.DebtPositionService;
import it.gov.pagopa.pu.debtpositions.service.create.IuvService;
import it.gov.pagopa.pu.debtpositions.service.create.ValidateDebtPositionService;
import it.gov.pagopa.pu.debtpositions.service.statusalign.DebtPositionHierarchyStatusAlignerService;
import it.gov.pagopa.pu.debtpositions.service.sync.DebtPositionSyncService;
import it.gov.pagopa.pu.debtpositions.utils.Constants;
import it.gov.pagopa.pu.debtpositions.utils.ErrorCodeConstants;
import it.gov.pagopa.pu.debtpositions.utils.InstallmentUtils;
import it.gov.pagopa.pu.debtpositions.utils.Utilities;
import it.gov.pagopa.pu.organization.dto.generated.Broker;
import it.gov.pagopa.pu.organization.dto.generated.Organization;
import it.gov.pagopa.pu.organization.dto.generated.OrganizationStationDTO;
import it.gov.pagopa.pu.organization.dto.generated.PagoPaInteractionModel;
import it.gov.pagopa.pu.workflowhub.dto.generated.PaymentEventType;
import it.gov.pagopa.pu.workflowhub.dto.generated.WorkflowCreatedDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static it.gov.pagopa.pu.debtpositions.utils.Utilities.getRandomicUUID;

@Service
@Primary
@Slf4j
public class DebtPositionCreationServiceImpl extends BaseDebtPositionOperationService implements DebtPositionCreationService {

  private final ValidateDebtPositionService validateDebtPositionService;
  private final IuvService iuvService;
  private final InstallmentNoPIIRepository installmentNoPIIRepository;
  private final DebtPositionTypeOrgRepository debtPositionTypeOrgRepository;
  private final DebtPositionProcessorService debtPositionProcessorService;
  private final CategoryResolverService categoryResolverService;
  private final OrganizationService organizationService;
  private final BrokerService brokerService;

  public DebtPositionCreationServiceImpl(AuthorizeOperatorOnDebtPositionTypeService authorizeOperatorOnDebtPositionTypeService,
                                         ValidateDebtPositionService validateDebtPositionService,
                                         DebtPositionService debtPositionService,
                                         IuvService iuvService,
                                         DebtPositionSyncService debtPositionSyncService,
                                         InstallmentNoPIIRepository installmentNoPIIRepository,
                                         DebtPositionProcessorService debtPositionProcessorService,
                                         OrganizationService organizationService,
                                         BrokerService brokerService,
                                         DebtPositionHierarchyStatusAlignerService debtPositionHierarchyStatusAlignerService,
                                         DebtPositionTypeOrgRepository debtPositionTypeOrgRepository, CategoryResolverService categoryResolverService
  ) {
    super(authorizeOperatorOnDebtPositionTypeService, debtPositionService, debtPositionSyncService,
      debtPositionProcessorService, organizationService, debtPositionHierarchyStatusAlignerService);
    this.validateDebtPositionService = validateDebtPositionService;
    this.iuvService = iuvService;
    this.installmentNoPIIRepository = installmentNoPIIRepository;
    this.debtPositionTypeOrgRepository = debtPositionTypeOrgRepository;
    this.debtPositionProcessorService = debtPositionProcessorService;
    this.categoryResolverService = categoryResolverService;
    this.organizationService = organizationService;
    this.brokerService = brokerService;
  }

  @Transactional
  @Override
  @SuppressWarnings("java:S6809") // Suppressing warning regarding invocation a Transactional method through current instance: this method is also Transactional
  public WorkflowCreatedDTO createDebtPosition(DebtPositionDTO debtPositionDTO, WfExecutionParameters wfExecutionParameters, String accessToken, String operatorExternalUserId) {
    log.info("Creating a DebtPosition having organizationId {}, debtPositionTypeOrgId {}, iupdOrg {}", debtPositionDTO.getOrganizationId(),
      debtPositionDTO.getDebtPositionTypeOrgId(), debtPositionDTO.getIupdOrg());

    List<InstallmentDTO> installment2operate = debtPositionDTO.getPaymentOptions().stream()
      .map(PaymentOptionDTO::getInstallments).flatMap(Collection::stream).toList();

    WorkflowCreatedDTO workflow = execute(debtPositionDTO, installment2operate,
      wfExecutionParameters, PaymentEventType.DP_CREATED, accessToken, operatorExternalUserId);

    log.info("DebtPosition created with id {}", debtPositionDTO.getDebtPositionId());
    return workflow;
  }

  @Override
  protected boolean isDebtPositionTypeOrgDisabledAllowed() {
    return false;
  }

  @Override
  protected void applyOperation(DebtPositionDTO debtPositionDTO, List<InstallmentDTO> installments2operate,
                                String accessToken, Organization org) {

    DebtPositionTypeOrg debtPositionTypeOrg = debtPositionTypeOrgRepository.findById(debtPositionDTO.getDebtPositionTypeOrgId()).orElse(null);
    checkDebtPosition(debtPositionDTO, org);

    debtPositionProcessorService.updateAmounts(debtPositionDTO);
    checkAllInstallments(debtPositionDTO, org, debtPositionTypeOrg, accessToken);
    validateDebtPositionService.validate(debtPositionDTO, org,  accessToken, debtPositionTypeOrg);

    if (DebtPositionStatus.UNPAID.equals(debtPositionDTO.getStatus())) {
      updateDebtPositionStatus(debtPositionDTO, DebtPositionStatus.TO_SYNC, PaymentOptionStatus.TO_SYNC, InstallmentStatus.TO_SYNC);
    } else if (DebtPositionStatus.DRAFT.equals(debtPositionDTO.getStatus())) {
      updateDebtPositionStatus(debtPositionDTO, DebtPositionStatus.DRAFT, PaymentOptionStatus.DRAFT, InstallmentStatus.DRAFT);
    } else if (DebtPositionStatus.PAID.equals(debtPositionDTO.getStatus())) {
      updateDebtPositionStatus(debtPositionDTO, DebtPositionStatus.PAID, PaymentOptionStatus.PAID, InstallmentStatus.PAID);
    }
  }

  private void updateDebtPositionStatus(DebtPositionDTO debtPositionDTO, DebtPositionStatus debtPositionStatus, PaymentOptionStatus paymentStatus,
                                        InstallmentStatus installmentStatus) {
    debtPositionDTO.setStatus(debtPositionStatus);
    debtPositionDTO.getPaymentOptions().forEach(paymentOption -> {
      paymentOption.setStatus(paymentStatus);
      paymentOption.getInstallments().forEach(installment -> {
        installment.setStatus(installmentStatus);
        if (debtPositionStatus.equals(DebtPositionStatus.TO_SYNC)) {
          installment.setSyncStatus(new InstallmentSyncStatus(InstallmentStatus.DRAFT, InstallmentStatus.UNPAID));
        }
      });
    });
  }

  private void checkAllInstallments(DebtPositionDTO debtPositionDTO, Organization org, DebtPositionTypeOrg debtPositionTypeOrg, String accessToken) {
    debtPositionDTO.getPaymentOptions().stream()
      .flatMap(po -> po.getInstallments().stream())
      .forEach(installment -> checkInstallment(debtPositionDTO, org, debtPositionTypeOrg, installment, accessToken));
  }

  @Override
  public void checkInstallment(DebtPositionDTO debtPositionDTO, Organization org, DebtPositionTypeOrg debtPositionTypeOrg, InstallmentDTO installmentDTO, String accessToken) {
    OrganizationStationDTO organizationStationDTO = organizationService.getOrganizationStation(org.getOrganizationId(), debtPositionDTO.getStationId(), accessToken)
      .orElseThrow(() -> new NotFoundException(ErrorCodeConstants.ERROR_CODE_ORGANIZATION_STATION_NOT_FOUND,
        String.format("Station not found having orgId %s and stationId %s for debtPosition %s", org.getOrganizationId(), debtPositionDTO.getStationId(), debtPositionDTO.getDebtPositionId())));

    if (Boolean.TRUE.equals(debtPositionDTO.getFlagPuPagoPaPayment())) {
      if (StringUtils.isNotBlank(installmentDTO.getIupdPagopa())) {
        throw new InvalidValueException(ErrorCodeConstants.ERROR_CODE_INVALID_IUPD_PAGOPA, "iupdPagopa must not be populated when flagPuPagoPaPayment is true");
      }
      String nav;
      Broker broker = Optional.ofNullable(brokerService.findById(org.getBrokerId(), accessToken))
        .orElseThrow(() -> new NotFoundException(ErrorCodeConstants.ERROR_CODE_BROKER_NOT_FOUND,
          String.format("Broker not found having brokerId %s for debtPosition %s", org.getBrokerId(), debtPositionDTO.getDebtPositionId())));
      if (installmentDTO.getIuv() != null) {
        nav = iuvService.validateIuvAndRetrieveNav(
          installmentDTO.getIuv(),
          organizationStationDTO.getSegregationCode(),
          broker
        );
      } else {
        String generatedIuv = iuvService.generateIuv(
          org,
          broker,
          organizationStationDTO.getSegregationCode()
        );
        nav = iuvService.iuv2Nav(generatedIuv);
        installmentDTO.setIuv(generatedIuv);
      }

      installmentDTO.setNav(nav);
      String iupdPagopa = org.getOrgFiscalCode() + "_" + getRandomicUUID();
      installmentDTO.setIupdPagopa(iupdPagopa);
    } else if (StringUtils.isBlank(installmentDTO.getIupdPagopa()) && PagoPaInteractionModel.ASYNC_GPD.equals(organizationStationDTO.getPagoPaInteractionModel())) {
      throw new InvalidValueException(ErrorCodeConstants.ERROR_CODE_MISSING_IUPD_PAGOPA, "iupdPagopa is mandatory when flagPuPagoPaPayment is false and pagoPaInteractionModel is gpd");
    }

    if (StringUtils.isBlank(installmentDTO.getIud())) {
      String iud = Utilities.getRandomIUD();
      installmentDTO.setIud(iud);
    }

    setSourceFlowName(installmentDTO, debtPositionDTO.getDebtPositionOrigin(), org.getIpaCode());

    verifyInstallmentUniqueness(debtPositionDTO, installmentDTO);

    populateFirstTransfer(installmentDTO, org, debtPositionTypeOrg, debtPositionDTO.getDebtPositionOrigin());
  }

  private void setSourceFlowName(InstallmentDTO installmentDTO, DebtPositionOrigin debtPositionOrigin, String orgIpaCode) {
    if(installmentDTO.getSourceFlowName() == null) {
      String now = LocalDate.now(Constants.ZONEID).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
      if (DebtPositionOrigin.ORDINARY.equals(debtPositionOrigin))
        installmentDTO.setSourceFlowName(orgIpaCode + "_IMPORT-DOVUTO_" + now);
      if (DebtPositionOrigin.SPONTANEOUS.equals(debtPositionOrigin))
        installmentDTO.setSourceFlowName(orgIpaCode + "_SPONTANEO_" + now);
      if (DebtPositionOrigin.SPONTANEOUS_SIL.equals(debtPositionOrigin))
        installmentDTO.setSourceFlowName(orgIpaCode + "_SPONTANEO-SIL_" + now);
      if (DebtPositionOrigin.SPONTANEOUS_PSP.equals(debtPositionOrigin))
        installmentDTO.setSourceFlowName(orgIpaCode + "_SPONTANEO-PSP_" + now);
    }
  }

  private void verifyInstallmentUniqueness(DebtPositionDTO debtPositionDTO, InstallmentDTO installmentDTO) {
    boolean isInstallmentDuplicate = installmentNoPIIRepository.isInstallmentExists(debtPositionDTO.getOrganizationId(), installmentDTO.getIud(), installmentDTO.getIuv(), installmentDTO.getNav(), InstallmentUtils.PRIMARY_ORG_DEBT_POSITION_ORIGINS);
    if (isInstallmentDuplicate) {
      log.error("Duplicate installments found for input Installment having IUD {}, IUV {}, NAV {} on organization {}", installmentDTO.getIud(), installmentDTO.getIuv(), installmentDTO.getNav(), debtPositionDTO.getOrganizationId());
      throw new ConflictException(ErrorCodeConstants.ERROR_CODE_INSTALLMENT_ALREADY_EXISTS, "Duplicate records found: the provided data conflicts with existing records");
    }
  }

  private void checkDebtPosition(DebtPositionDTO debtPositionDTO, Organization org) {
    if (StringUtils.isBlank(debtPositionDTO.getIupdOrg())) {
      debtPositionDTO.setIupdOrg(Utilities.generateRandomIupd(org.getOrgFiscalCode()));
    }
  }

  private void populateFirstTransfer(InstallmentDTO installmentDTO, Organization organization, DebtPositionTypeOrg debtPositionTypeOrg, DebtPositionOrigin debtPositionOrigin) {
    if (installmentDTO.getTransfers().stream()
      .anyMatch(transferDTO -> transferDTO.getTransferIndex() == 1)) {
      return;
    }

    String category = categoryResolverService.resolveCategory(installmentDTO.getLegacyPaymentMetadata(), debtPositionTypeOrg.getDebtPositionTypeId(), organization.getOrgTypeCode(), debtPositionOrigin);

    Long totalAmountOtherTransfers = installmentDTO.getTransfers().stream()
      .mapToLong(TransferDTO::getAmountCents).sum();

    Pair<String, String> resolvedIbanAndPostalIban = Utilities.resolveIbanAndPostalIban(
      debtPositionTypeOrg.getIban(),
      debtPositionTypeOrg.getPostalIban(),
      organization.getIban(),
      organization.getPostalIban()
    );

    TransferDTO firstTransfer = TransferDTO.builder()
      .transferIndex(1)
      .orgFiscalCode(organization.getOrgFiscalCode())
      .orgName(organization.getOrgName())
      .iban(resolvedIbanAndPostalIban.getLeft())
      .postalIban(resolvedIbanAndPostalIban.getRight())
      .category(category)
      .amountCents(installmentDTO.getAmountCents() - totalAmountOtherTransfers)
      .remittanceInformation(installmentDTO.getRemittanceInformation())
      .build();

    installmentDTO.addTransfersItem(firstTransfer);
  }

}

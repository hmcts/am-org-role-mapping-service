package uk.gov.hmcts.reform.orgrolemapping.provider;

import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.StatelessKieSession;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import uk.gov.hmcts.reform.orgrolemapping.config.EnvironmentConfiguration;
import uk.gov.hmcts.reform.orgrolemapping.data.UserRefreshQueueRepository;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.UserAccessProfile;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.CRDService;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.JRDService;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.JudicialBookingService;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.JudicialRefreshOrchestrator;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.PrdService;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.ProfessionalRefreshOrchestrationHelper;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.ProfessionalRefreshOrchestrator;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.RefreshOrchestrator;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.ParseRequestService;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.PersistenceService;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.RequestMappingService;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.RetrieveDataService;
import uk.gov.hmcts.reform.orgrolemapping.domain.service.RoleAssignmentService;
import uk.gov.hmcts.reform.orgrolemapping.monitoring.service.ProcessEventTracker;
import uk.gov.hmcts.reform.orgrolemapping.util.SecurityUtils;

import java.util.List;

import static org.mockito.Mockito.when;

@TestConfiguration
public class ProviderTestConfiguration {
    private final CRDService crdService = Mockito.mock(CRDService.class);
    private final JRDService jrdService = Mockito.mock(JRDService.class);
    private final PrdService prdService = Mockito.mock(PrdService.class);
    private final UserRefreshQueueRepository userRefreshQueueRepository =
            Mockito.mock(UserRefreshQueueRepository.class);
    private final SecurityUtils securityUtils = Mockito.mock(SecurityUtils.class);
    private final ProfessionalRefreshOrchestrationHelper professionalRefreshOrchestrationHelper =
            Mockito.mock(ProfessionalRefreshOrchestrationHelper.class);
    private final CacheManager cacheManager = Mockito.mock(CacheManager.class);
    private final JudicialBookingService judicialBookingService = Mockito.mock(JudicialBookingService.class);
    private final RoleAssignmentService roleAssignmentService = Mockito.mock(RoleAssignmentService.class);
    private final PersistenceService persistenceService = Mockito.mock(PersistenceService.class);
    private final ProcessEventTracker processEventTracker = Mockito.mock(ProcessEventTracker.class);

    @Bean
    @Primary
    CRDService crdService() {
        return crdService;
    }

    @Bean
    @Primary
    JRDService jrdService() {
        return jrdService;
    }

    @Bean
    @Primary
    PrdService prdService() {
        return prdService;
    }

    @Bean
    @Primary
    UserRefreshQueueRepository userRefreshQueueRepository() {
        return userRefreshQueueRepository;
    }

    @Bean
    @Primary
    SecurityUtils securityUtils() {
        return securityUtils;
    }

    @Bean
    @Primary
    ProfessionalRefreshOrchestrationHelper professionalRefreshOrchestrationHelper() {
        return professionalRefreshOrchestrationHelper;
    }

    @Bean
    @Primary
    CacheManager cacheManager() {
        return cacheManager;
    }

    @Bean
    @Primary
    JudicialBookingService judicialBookingService() {
        return judicialBookingService;
    }

    @Bean
    @Primary
    RoleAssignmentService roleAssignmentService() {
        return roleAssignmentService;
    }

    @Bean
    @Primary
    PersistenceService persistenceService() {
        return persistenceService;
    }

    @Bean
    @Primary
    ProcessEventTracker processEventTracker() {
        return processEventTracker;
    }

    private KieServices kieServices = KieServices.Factory.get();

    @Bean
    @Primary
    public RetrieveDataService getRetrieveDataService() {
        return new RetrieveDataService(getParseRequestService(), crdService, jrdService, true);
    }

    @Bean
    @Primary
    public RequestMappingService<UserAccessProfile> getRequestMappingService() {
        return new RequestMappingService<>(persistenceService, getEnvironmentConfiguration(), roleAssignmentService,
                getStatelessKieSession(), securityUtils);
    }

    @Bean
    @Primary
    public ParseRequestService getParseRequestService() {
        return new ParseRequestService();
    }

    @Bean
    @Primary
    public EnvironmentConfiguration getEnvironmentConfiguration() {
        EnvironmentConfiguration environmentConfiguration = Mockito.mock(EnvironmentConfiguration.class);
        when(environmentConfiguration.getEnvironment()).thenReturn("pr");
        return environmentConfiguration;
    }

    @Bean
    @Primary
    public RefreshOrchestrator refreshOrchestrator() {
        return new RefreshOrchestrator(
                getRetrieveDataService(),
                getRequestMappingService(),
                getParseRequestService(),
                crdService,
                persistenceService,
                securityUtils,
                judicialBookingService,
                "1",
                "descending",
                "1",
                List.of("am_org_role_mapping_service", "am_role_assignment_refresh_batch"),
                true
        );
    }

    @Bean
    @Primary
    public JudicialRefreshOrchestrator judicialRefreshOrchestrator() {
        return new JudicialRefreshOrchestrator(getRetrieveDataService(), getParseRequestService(),
                judicialBookingService, getRequestMappingService());
    }

    @Bean
    @Primary
    public ProfessionalRefreshOrchestrator professionalRefreshOrchestrator() {
        return new ProfessionalRefreshOrchestrator(
            userRefreshQueueRepository,
            prdService,
            professionalRefreshOrchestrationHelper,
            processEventTracker
        );
    }

    @Bean
    public KieContainer kieContainer() {
        return kieServices.getKieClasspathContainer();
    }

    @Bean
    public StatelessKieSession getStatelessKieSession() {
        return kieContainer().newStatelessKieSession("org-role-mapping-validation-session");
    }
}

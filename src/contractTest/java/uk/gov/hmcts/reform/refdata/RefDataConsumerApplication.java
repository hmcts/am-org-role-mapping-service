package uk.gov.hmcts.reform.refdata;

import org.mockito.Mockito;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import uk.gov.hmcts.reform.idam.client.IdamClient;
import uk.gov.hmcts.reform.orgrolemapping.feignclients.CRDFeignClient;
import uk.gov.hmcts.reform.orgrolemapping.feignclients.PRDFeignClient;
import uk.gov.hmcts.reform.orgrolemapping.oidc.IdamRepository;
import uk.gov.hmcts.reform.orgrolemapping.oidc.OIdcAdminConfiguration;
import uk.gov.hmcts.reform.orgrolemapping.util.SecurityUtils;

@SpringBootApplication(exclude = IdamClient.class)
@EnableFeignClients(clients = {
    CRDFeignClient.class,
    PRDFeignClient.class
})
public class RefDataConsumerApplication {

    @Bean
    @Primary
    IdamClient idamClient() {
        return Mockito.mock(IdamClient.class);
    }

    @Bean
    @Primary
    SecurityUtils securityUtils() {
        return Mockito.mock(SecurityUtils.class);
    }

    @Bean
    @Primary
    IdamRepository idamRepository() {
        return Mockito.mock(IdamRepository.class);
    }

    @Bean
    @Primary
    OIdcAdminConfiguration oidcAdminConfiguration() {
        return Mockito.mock(OIdcAdminConfiguration.class);
    }
}

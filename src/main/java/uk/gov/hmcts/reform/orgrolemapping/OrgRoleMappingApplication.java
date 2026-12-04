package uk.gov.hmcts.reform.orgrolemapping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.retry.annotation.EnableRetry;
import uk.gov.hmcts.reform.authorisation.ServiceAuthorisationApi;

@EnableCaching
@SpringBootApplication(scanBasePackages = {"uk.gov.hmcts.reform.orgrolemapping"})
@EnableRetry
@EnableFeignClients(basePackages = {
    "uk.gov.hmcts.reform.orgrolemapping"}, basePackageClasses = {ServiceAuthorisationApi.class})
public class OrgRoleMappingApplication {

    public static void main(final String[] args) {
        SpringApplication.run(OrgRoleMappingApplication.class);
    }
}

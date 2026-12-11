package uk.gov.hmcts.reform.orgrolemapping.oidc;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Getter
@Component
public class OIdcAdminConfiguration {

    private String userId;
    private String password;
    private String clientId;
    private String clientSecret;
    private String scope;

    @Autowired
    public OIdcAdminConfiguration(
            @Value("${spring.security.oauth2.client.registration.idam_orm.client-id:}") String clientId,
            @Value("${spring.security.oauth2.client.registration.idam_orm.client-secret:}") String clientSecret,
            @Value("${idam.client.admin.userId:}") String userId,
            @Value("${idam.client.admin.secret:}") String password,
            @Value("${spring.security.oauth2.client.registration.idam_orm.scope:}") String scope
    ) {
        this.clientId = clientId;
        this.userId = userId;
        this.password = password;
        this.clientSecret = clientSecret;
        this.scope = scope;
    }

}

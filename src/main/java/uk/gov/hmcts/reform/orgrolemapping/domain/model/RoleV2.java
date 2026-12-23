package uk.gov.hmcts.reform.orgrolemapping.domain.model;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class RoleV2 implements Serializable {

    private String jurisdictionRoleName;
    private String jurisdictionRoleId;
    private LocalDate startDate;
    private LocalDate endDate;
}

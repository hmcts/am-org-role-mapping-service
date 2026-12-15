package uk.gov.hmcts.reform.orgrolemapping.domain.service;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.CaseWorkerAccessProfile;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.FeatureFlag;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.RoleAssignment;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.constants.RoleAssignmentConstants.RoleName;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.ActorIdType;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.Classification;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.FeatureFlagEnum;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.GrantType;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.Jurisdiction;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.RoleCategory;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.RoleType;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.crd.JobTitle;
import uk.gov.hmcts.reform.orgrolemapping.helper.UserAccessProfileBuilder;

import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uk.gov.hmcts.reform.orgrolemapping.domain.service.DroolPossessionsHearingJudicialRoleMappingTest.HEARING_VIEWER_ATTRIBUTES;

@Slf4j
@ExtendWith(MockitoExtension.class)
class DroolPossessionsHearingStaffRoleMappingTest extends DroolBase {

    private static final String REGION_ID = "LDN";

    @ParameterizedTest
    @EnumSource(value = JobTitle.class, names = {"WLU_ADMIN", "WLU_TEAM_LEADER", "BAILIFF_ADMIN"})
    void assignsAdminRolesForHearingViewerOnly(JobTitle jobTitle) {
        CaseWorkerAccessProfile cap = createCaseWorkerAccessProfile(jobTitle, false);
        List<RoleAssignment> roleAssignments = calculateRoleAssignments(cap, FeatureFlagEnum.POSSESSIONS_WA_1_2, true);

        assertEquals(1, roleAssignments.size());
        assertThat(roleAssignments, containsInAnyOrder(
                createRoleAssignment(
                        cap.getId(),
                        RoleName.HEARING_VIEWER,
                        RoleCategory.ADMIN,
                        GrantType.STANDARD,
                        Classification.PUBLIC,
                        false, HEARING_VIEWER_ATTRIBUTES)));
    }

    @ParameterizedTest
    @CsvSource({
        "HEARING_CENTRE_TEAM_LEADER, ADMIN",
        "HEARING_CENTRE_ADMIN, ADMIN",
        "CTSC_TEAM_LEADER, CTSC",
        "CTSC_ADMIN, CTSC"})
    void assignsAdminRolesForHearingViewerAndHearingManager(JobTitle jobTitle, RoleCategory roleCategory) {
        CaseWorkerAccessProfile cap = createCaseWorkerAccessProfile(jobTitle, false);
        List<RoleAssignment> roleAssignments = calculateRoleAssignments(cap, FeatureFlagEnum.POSSESSIONS_WA_1_2, true);

        assertEquals(2, roleAssignments.size());
        assertThat(roleAssignments, containsInAnyOrder(
                createRoleAssignment(
                        cap.getId(),
                        RoleName.HEARING_VIEWER,
                        roleCategory,
                        GrantType.STANDARD,
                        Classification.PUBLIC,
                        false, HEARING_VIEWER_ATTRIBUTES),
                createRoleAssignment(
                        cap.getId(),
                        RoleName.HEARING_MANAGER,
                        roleCategory,
                        GrantType.STANDARD,
                        Classification.PUBLIC,
                        false, HEARING_VIEWER_ATTRIBUTES)));
    }

    @Test
    void doesNotAssignRolesForHearing_wrong_JobTitle() {
        CaseWorkerAccessProfile cap = createCaseWorkerAccessProfile(JobTitle.BAILIFF, false);

        List<RoleAssignment> roleAssignments = calculateRoleAssignments(cap, FeatureFlagEnum.POSSESSIONS_WA_1_2, true);

        assertTrue(roleAssignments.isEmpty());
    }

    @Test
    void doesNotAssignRolesForHearingViewer_suspended() {
        CaseWorkerAccessProfile cap = createCaseWorkerAccessProfile(JobTitle.BAILIFF_ADMIN, true);
        List<RoleAssignment> roleAssignments = calculateRoleAssignments(cap, FeatureFlagEnum.POSSESSIONS_WA_1_2, true);

        assertTrue(roleAssignments.isEmpty());
    }

    @Test
    void doesNotAssignRolesForHearingViewer_wrong_serviceCode() {
        CaseWorkerAccessProfile cap = createCaseWorkerAccessProfile(JobTitle.BAILIFF_ADMIN, false);
        cap.setServiceCode("AAA2");

        List<RoleAssignment> roleAssignments = calculateRoleAssignments(cap, FeatureFlagEnum.POSSESSIONS_WA_1_2, true);

        assertTrue(roleAssignments.isEmpty());
    }

    @Test
    void doesNotAssignRolesForHearingViewer_featureFlag_disabled() {
        CaseWorkerAccessProfile cap = createCaseWorkerAccessProfile(JobTitle.BAILIFF_ADMIN, false);

        List<RoleAssignment> roleAssignments = calculateRoleAssignments(cap, FeatureFlagEnum.POSSESSIONS_WA_1_2, false);

        assertTrue(roleAssignments.isEmpty());
    }

    @Test
    void doesNotAssignRolesForHearingViewer_wrong_featureFlag() {
        CaseWorkerAccessProfile cap = createCaseWorkerAccessProfile(JobTitle.BAILIFF_ADMIN, false);

        List<RoleAssignment> roleAssignments = calculateRoleAssignments(cap, FeatureFlagEnum.POSSESSIONS_WA_1_1, true);

        assertTrue(roleAssignments.isEmpty());
    }

    @Test
    void doesNotAssignRolesForHearingManager_suspended() {
        CaseWorkerAccessProfile cap = createCaseWorkerAccessProfile(JobTitle.HEARING_CENTRE_TEAM_LEADER, true);
        List<RoleAssignment> roleAssignments = calculateRoleAssignments(cap, FeatureFlagEnum.POSSESSIONS_WA_1_2, true);

        assertTrue(roleAssignments.isEmpty());
    }

    @Test
    void doesNotAssignRolesForHearingManager_wrong_serviceCode() {
        CaseWorkerAccessProfile cap = createCaseWorkerAccessProfile(JobTitle.HEARING_CENTRE_TEAM_LEADER, false);
        cap.setServiceCode("AAA2");

        List<RoleAssignment> roleAssignments = calculateRoleAssignments(cap, FeatureFlagEnum.POSSESSIONS_WA_1_2, true);

        assertTrue(roleAssignments.isEmpty());
    }

    @Test
    void doesNotAssignRolesForHearingManager_featureFlag_disabled() {
        CaseWorkerAccessProfile cap = createCaseWorkerAccessProfile(JobTitle.HEARING_CENTRE_TEAM_LEADER, false);

        List<RoleAssignment> roleAssignments = calculateRoleAssignments(cap, FeatureFlagEnum.POSSESSIONS_WA_1_2, false);

        assertTrue(roleAssignments.isEmpty());
    }

    @Test
    void doesNotAssignRolesForHearingManager_wrong_featureFlag() {
        CaseWorkerAccessProfile cap = createCaseWorkerAccessProfile(JobTitle.HEARING_CENTRE_TEAM_LEADER, false);

        List<RoleAssignment> roleAssignments = calculateRoleAssignments(cap, FeatureFlagEnum.POSSESSIONS_WA_1_1, true);

        assertTrue(roleAssignments.isEmpty());
    }

    private CaseWorkerAccessProfile createCaseWorkerAccessProfile(
            JobTitle jobTitle, boolean isSuspended) {
        CaseWorkerAccessProfile cap = UserAccessProfileBuilder.buildUserAccessProfileForRoleId5();
        cap.setRoleId(jobTitle.getRoleId());
        cap.setRoleName(jobTitle.getRoleName());
        cap.setSuspended(isSuspended);
        cap.setServiceCode(Jurisdiction.POSSESSIONS.getServiceCodes().getFirst());
        cap.setRegionId(REGION_ID);
        return cap;
    }

    private static RoleAssignment createRoleAssignment(
            String actorId,
            String roleName,
            RoleCategory roleCategory,
            GrantType grantType,
            Classification classification,
            boolean isReadOnly,
            Map<String, JsonNode> attributes) {
        return RoleAssignment.builder()
                .actorId(actorId)
                .roleName(roleName)
                .grantType(grantType)
                .classification(classification)
                .readOnly(isReadOnly)
                .attributes(attributes)
                .actorIdType(ActorIdType.IDAM)
                .roleCategory(roleCategory)
                .roleType(RoleType.ORGANISATION)
                .build();
    }

    private List<RoleAssignment> calculateRoleAssignments(
            CaseWorkerAccessProfile cap, FeatureFlagEnum featureFlagEnum, boolean isFeatureFlagEnabled) {

        judicialAccessProfiles.clear();
        judicialOfficeHolders.clear();
        allProfiles.clear();

        allProfiles.add(cap);

        List<FeatureFlag> featureFlags = getFeatureFlags(featureFlagEnum.getValue(), isFeatureFlagEnabled);

        List<RoleAssignment> roleAssignments =
            buildExecuteKieSession(featureFlags);

        log.info("Returned possession roles: {}",
                roleAssignments.stream().map(RoleAssignment::getRoleName).toList());

        return roleAssignments;
    }
}

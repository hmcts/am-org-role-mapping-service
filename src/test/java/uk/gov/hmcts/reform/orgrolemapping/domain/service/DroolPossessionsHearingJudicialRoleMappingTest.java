package uk.gov.hmcts.reform.orgrolemapping.domain.service;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.Authorisation;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.JudicialAccessProfile;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.FeatureFlag;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.RoleAssignment;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.RoleV2;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.constants.JudicialAccessProfile.AppointmentType;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.constants.RoleAssignmentConstants.Attributes;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.constants.RoleAssignmentConstants.RoleName;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.ActorIdType;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.Classification;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.FeatureFlagEnum;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.GrantType;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.Jurisdiction;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.RoleCategory;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.RoleType;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.WorkType;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.jrd.Appointment;
import uk.gov.hmcts.reform.orgrolemapping.util.JacksonUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uk.gov.hmcts.reform.orgrolemapping.helper.UserAccessProfileBuilder.PRIMARY_LOCATION_ID;

@Slf4j
@ExtendWith(MockitoExtension.class)
class DroolPossessionsHearingJudicialRoleMappingTest extends DroolBase {

    private static final String USER_ID = "3168da13-00b3-41e3-81fa-cbc71ac28a69";
    private static final String REGION_ID = "LDN";
    private static final ZonedDateTime YESTERDAY_DATE_TIME = ZonedDateTime.now(ZoneOffset.UTC).minusDays(1);
    private static final ZonedDateTime TOMORROW_DATE_TIME = ZonedDateTime.now(ZoneOffset.UTC).plusDays(1);

    private static final Map<String, JsonNode> HEARING_VIEWER_ATTRIBUTES = Map.of(
        Attributes.Name.JURISDICTION, JacksonUtils.convertObjectIntoJsonNode(Jurisdiction.POSSESSIONS.getName()),
        Attributes.Name.PRIMARY_LOCATION, JacksonUtils.convertObjectIntoJsonNode(PRIMARY_LOCATION_ID));

    private static final Map<String, JsonNode> STANDARD_ATTRIBUTES = Map.of(
            Attributes.Name.JURISDICTION, JacksonUtils.convertObjectIntoJsonNode(Jurisdiction.POSSESSIONS.getName()),
            Attributes.Name.PRIMARY_LOCATION, JacksonUtils.convertObjectIntoJsonNode(PRIMARY_LOCATION_ID),
            Attributes.Name.CONTRACT_TYPE, JacksonUtils.convertObjectIntoJsonNode(Attributes.ContractType.SALARIED),
            Attributes.Name.REGION, JacksonUtils.convertObjectIntoJsonNode(REGION_ID),
            Attributes.Name.WORK_TYPES, JacksonUtils.convertObjectIntoJsonNode(
                    WorkType.joinValues(
                            WorkType.HEARING_WORK,
                            WorkType.ROUTINE_WORK,
                            WorkType.DECISION_MAKING_WORK,
                            WorkType.APPLICATIONS).replace(", ", ",")));

    private static final Map<String, JsonNode> APPEALS_ATTRIBUTES = Map.of(
            Attributes.Name.JURISDICTION, JacksonUtils.convertObjectIntoJsonNode(Jurisdiction.POSSESSIONS.getName()),
            Attributes.Name.PRIMARY_LOCATION, JacksonUtils.convertObjectIntoJsonNode(PRIMARY_LOCATION_ID),
            Attributes.Name.CONTRACT_TYPE, JacksonUtils.convertObjectIntoJsonNode(Attributes.ContractType.SALARIED),
            Attributes.Name.REGION, JacksonUtils.convertObjectIntoJsonNode(REGION_ID),
            Attributes.Name.WORK_TYPES, JacksonUtils.convertObjectIntoJsonNode(WorkType.APPEALS.getValue()));

    private static final Map<String, JsonNode> SALARIED_ATTRIBUTES = Map.of(
            Attributes.Name.CONTRACT_TYPE, JacksonUtils.convertObjectIntoJsonNode(Attributes.ContractType.SALARIED));

    @Test
    void assignsRolesForCircuitJudge() {
        JudicialAccessProfile jap = createJudicialAccessProfile(
                Appointment.CIRCUIT_JUDGE, Jurisdiction.POSSESSIONS, TOMORROW_DATE_TIME);
        List<RoleAssignment> roleAssignments = calculateRoleAssignments(jap, FeatureFlagEnum.POSSESSIONS_WA_1_2, true);

        assertEquals(4, roleAssignments.size());
        assertThat(roleAssignments, containsInAnyOrder(
                createRoleAssignment(
                        jap.getUserId(),
                        RoleName.HMCTS_JUDICIARY,
                        GrantType.BASIC,
                        Classification.PRIVATE,
                        true,
                        SALARIED_ATTRIBUTES,
                        false),
                createRoleAssignment(
                        jap.getUserId(),
                        RoleName.HEARING_VIEWER,
                        GrantType.STANDARD,
                        Classification.PUBLIC,
                        false,
                        HEARING_VIEWER_ATTRIBUTES,
                        true),
                createRoleAssignment(
                        jap.getUserId(),
                        RoleName.JUDGE,
                        GrantType.STANDARD,
                        Classification.PUBLIC,
                        false,
                        STANDARD_ATTRIBUTES,
                        true),
                createRoleAssignment(
                        jap.getUserId(),
                        RoleName.CIRCUIT_JUDGE,
                        GrantType.STANDARD,
                        Classification.PUBLIC,
                        false,
                        APPEALS_ATTRIBUTES,
                        true)));
    }

    @Test
    void doesNotAssignRolesForCircuitJudge_featureFlag_disabled() {
        JudicialAccessProfile jap = createJudicialAccessProfile(
                Appointment.CIRCUIT_JUDGE, Jurisdiction.POSSESSIONS, TOMORROW_DATE_TIME);

        List<RoleAssignment> roleAssignments = calculateRoleAssignments(jap, FeatureFlagEnum.POSSESSIONS_WA_1_2, false);

        assertTrue(roleAssignments.isEmpty());
    }

    @Test
    void doesNotAssignHearingViewerRoleForCircuitJudge_wrong_featureFlag() {
        JudicialAccessProfile jap = createJudicialAccessProfile(
                Appointment.CIRCUIT_JUDGE, Jurisdiction.POSSESSIONS, TOMORROW_DATE_TIME);

        List<RoleAssignment> roleAssignments = calculateRoleAssignments(jap, FeatureFlagEnum.POSSESSIONS_WA_1_1, true);

        // still gets standard possessions judicial roles
        assertEquals(3, roleAssignments.size());
        assertThat(roleAssignments, containsInAnyOrder(
                createRoleAssignment(
                        jap.getUserId(),
                        RoleName.HMCTS_JUDICIARY,
                        GrantType.BASIC,
                        Classification.PRIVATE,
                        true,
                        SALARIED_ATTRIBUTES,
                        false),
                createRoleAssignment(
                        jap.getUserId(),
                        RoleName.JUDGE,
                        GrantType.STANDARD,
                        Classification.PUBLIC,
                        false,
                        STANDARD_ATTRIBUTES,
                        true),
                createRoleAssignment(
                        jap.getUserId(),
                        RoleName.CIRCUIT_JUDGE,
                        GrantType.STANDARD,
                        Classification.PUBLIC,
                        false,
                        APPEALS_ATTRIBUTES,
                        true)));
    }

    @Test
    void doesNotAssignRolesForCircuitJudge_wrong_ServiceCode() {
        JudicialAccessProfile jap = createJudicialAccessProfile(
                Appointment.CIRCUIT_JUDGE, Jurisdiction.POSSESSIONS, TOMORROW_DATE_TIME);
        jap.setAuthorisations(List.of(
                Authorisation.builder()
                        .serviceCodes(Jurisdiction.CIVIL.getServiceCodes())
                        .jurisdiction(Jurisdiction.CIVIL.getName())
                        .endDate(LocalDateTime.now().plusYears(1L))
                        .build()));

        List<RoleAssignment> roleAssignments = calculateRoleAssignments(jap, FeatureFlagEnum.POSSESSIONS_WA_1_2, true);

        assertTrue(roleAssignments.isEmpty());
    }

    @Test
    void doesNotAssignRolesForCircuitJudge_wrong_Jurisdiction() {
        JudicialAccessProfile jap = createJudicialAccessProfile(
                Appointment.CIRCUIT_JUDGE, Jurisdiction.CIVIL, TOMORROW_DATE_TIME);

        List<RoleAssignment> roleAssignments = calculateRoleAssignments(jap, FeatureFlagEnum.POSSESSIONS_WA_1_2, true);

        assertTrue(roleAssignments.isEmpty());
    }

    @Test
    void doesNotAssignRolesForCircuitJudge_not_active() {
        JudicialAccessProfile jap = createJudicialAccessProfile(
                Appointment.CIRCUIT_JUDGE, Jurisdiction.POSSESSIONS, YESTERDAY_DATE_TIME);
        List<RoleAssignment> roleAssignments = calculateRoleAssignments(jap, FeatureFlagEnum.POSSESSIONS_WA_1_2, true);

        assertTrue(roleAssignments.isEmpty());
    }

    private JudicialAccessProfile createJudicialAccessProfile(
            Appointment appointment, Jurisdiction jurisdiction, ZonedDateTime endDateTime) {
        return JudicialAccessProfile.builder()
                .appointment(appointment.getName())
                .appointmentCode(appointment.getCodes().getFirst())
                .appointmentType(AppointmentType.SALARIED)
                .userId(USER_ID)
                .roles(List.of(LegacyAdditionalRole.ANY_OTHER_ROLE.getName()))
                .regionId(REGION_ID)
                .primaryLocationId(PRIMARY_LOCATION_ID)
                .ticketCodes(Jurisdiction.POSSESSIONS.getServiceCodes())
                .beginTime(YESTERDAY_DATE_TIME)
                .endTime(endDateTime)
                .additionalRoles(List.of(RoleV2.builder()
                        .jurisdictionRoleName(LegacyAdditionalRole.ANY_OTHER_ROLE.getName())
                        .jurisdictionRoleId(LegacyAdditionalRole.ANY_OTHER_ROLE.getCodes().getFirst()) 
                        .startDate(LocalDate.now().minusDays(20L))
                        .endDate(LocalDate.now().plusDays(20L)) 
                        .build()))
                .authorisations(List.of(
                        Authorisation.builder()
                                .serviceCodes(jurisdiction.getServiceCodes())
                                .jurisdiction(jurisdiction.getName())
                                .endDate(LocalDateTime.now().plusYears(1L))
                                .build()))
                .build();
    }

    private static RoleAssignment createRoleAssignment(
            String actorId,
            String roleName,
            GrantType grantType,
            Classification classification,
            boolean isReadOnly,
            Map<String, JsonNode> attributes,
            boolean hasAuthorisations) {
        RoleAssignment roleAssignment = RoleAssignment.builder()
                .actorId(actorId)
                .roleName(roleName)
                .grantType(grantType)
                .classification(classification)
                .readOnly(isReadOnly)
                .attributes(attributes)
                .actorIdType(ActorIdType.IDAM)
                .roleCategory(RoleCategory.JUDICIAL)
                .roleType(RoleType.ORGANISATION)
                .beginTime(YESTERDAY_DATE_TIME)
                .endTime(TOMORROW_DATE_TIME.plusDays(1))
                .build();

        if (hasAuthorisations) {
            roleAssignment.setAuthorisations(Jurisdiction.POSSESSIONS.getServiceCodes());
        }

        return roleAssignment;
    }

    private List<RoleAssignment> calculateRoleAssignments(
            JudicialAccessProfile jap, FeatureFlagEnum featureFlagEnum, boolean isFeatureFlagEnabled) {

        judicialAccessProfiles.clear();
        judicialOfficeHolders.clear();
        allProfiles.clear();

        judicialAccessProfiles.add(jap);

        // need office holder rules to execute which are in a different flag
        List<FeatureFlag> featureFlags = new ArrayList<>();
        featureFlags.addAll(getFeatureFlags(FeatureFlagEnum.POSSESSIONS_WA_1_0.getValue(), isFeatureFlagEnabled));
        featureFlags.addAll(getFeatureFlags(featureFlagEnum.getValue(), isFeatureFlagEnabled));

        List<RoleAssignment> roleAssignments = buildExecuteKieSession(featureFlags);

        log.info("Returned possession roles: {}",
                roleAssignments.stream().map(RoleAssignment::getRoleName).toList());

        return roleAssignments;
    }
}

package uk.gov.hmcts.reform.orgrolemapping.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.cfg.ConstructorDetector;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.hmcts.reform.idam.client.models.UserInfo;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.AssignmentRequest;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.CaseWorkerProfile;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.CaseWorkerProfilesResponse;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.JRDUserRequest;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.JudicialBooking;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.JudicialProfileV2;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.OrganisationInfo;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.RoleAssignment;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.RoleAssignmentRequestResource;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.UserRequest;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.enums.ActorIdType;
import uk.gov.hmcts.reform.orgrolemapping.helper.UserAccessProfileBuilder;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JacksonDataIntegrityTest {

    private static final ObjectMapper BOOT_MAPPER = productionBootMapper();

    @Test
    void caseWorkerProfile_readsSnakeCaseGoldenFixture() throws Exception {
        String json = Files.readString(Paths.get("src/main/resources/userProfileSample.json"));

        CaseWorkerProfile profile = JacksonUtils.MAPPER.readValue(json, CaseWorkerProfile.class);

        assertEquals("21334a2b-79ce-44eb-9168-2d49a744be9c", profile.getId());
        assertEquals("Sam", profile.getFirstName());
        assertEquals("Manuel", profile.getLastName());
        assertEquals("sam.manuel@gmail.com", profile.getEmailId());
        assertEquals(1L, profile.getRegionId());
        assertFalse(profile.isSuspended());
        assertEquals(LocalDateTime.parse("2020-04-28T16:00:49"), profile.getCreatedTime());
        assertEquals("senior-tribunal-caseworker", profile.getRole().get(0).getRoleName());
        assertTrue(profile.getRole().get(0).isPrimary());
        assertEquals("Aberdeen Tribunal Hearing Centre", profile.getBaseLocation().get(0).getLocation());
        assertEquals("BFA1", profile.getWorkArea().get(0).getServiceCode());
    }

    @Test
    void caseWorkerProfile_writesSnakeCaseAndRejectsCamelCaseNames() throws Exception {
        CaseWorkerProfile profile = CaseWorkerProfile.builder()
                .id("21334a2b-79ce-44eb-9168-2d49a744be9c")
                .firstName("Sam")
                .lastName("Manuel")
                .emailId("sam.manuel@gmail.com")
                .regionId(1L)
                .suspended(false)
                .createdTime(LocalDateTime.parse("2020-04-28T16:00:49"))
                .build();

        String json = JacksonUtils.MAPPER.writeValueAsString(profile);

        assertTrue(json.contains("\"first_name\":\"Sam\""));
        assertTrue(json.contains("\"last_name\":\"Manuel\""));
        assertTrue(json.contains("\"email_id\":\"sam.manuel@gmail.com\""));
        assertTrue(json.contains("\"region_id\":1"));
        assertTrue(json.contains("\"created_time\":\"2020-04-28T16:00:49\""));
        assertFalse(json.contains("\"firstName\""));
        assertFalse(json.contains("\"lastName\""));
        assertFalse(json.contains("\"emailId\""));
        assertFalse(json.contains("\"regionId\""));
        assertFalse(json.contains("\"createdTime\""));
    }

    @Test
    void caseWorkerProfile_ignoresCamelCasePayloadWhenSnakeCaseIsRequired() throws Exception {
        CaseWorkerProfile profile = JacksonUtils.MAPPER.readValue(
                "{\"firstName\":\"Sam\",\"lastName\":\"Manuel\"}",
                CaseWorkerProfile.class
        );

        assertNull(profile.getFirstName());
        assertNull(profile.getLastName());
    }

    @Test
    void caseWorkerProfile_defaultsOmittedBooleanPrimitive() throws Exception {
        CaseWorkerProfile profile = JacksonUtils.MAPPER.readValue(
                "{\"id\":\"21334a2b-79ce-44eb-9168-2d49a744be9c\",\"first_name\":\"Sam\"}",
                CaseWorkerProfile.class
        );

        assertEquals("Sam", profile.getFirstName());
        assertFalse(profile.isSuspended());
    }

    @Test
    void judicialProfileV2_readsAndWritesSnakeCaseGoldenFixture() throws Exception {
        String json = Files.readString(Paths.get("src/main/resources/judicialProfileSampleV2.json"));

        JudicialProfileV2 profile = JacksonUtils.MAPPER.readValue(json, JudicialProfileV2.class);

        assertEquals("37395", profile.getSidamId());
        assertEquals("Joe", profile.getKnownAs());
        assertEquals("Bloggs", profile.getSurname());
        assertEquals("Joe Bloggs", profile.getFullName());
        assertEquals("EMP62506@ejudiciary.net", profile.getEmailId());

        String written = JacksonUtils.MAPPER.writeValueAsString(profile);
        assertTrue(written.contains("\"sidam_id\":\"37395\""));
        assertTrue(written.contains("\"known_as\":\"Joe\""));
        assertTrue(written.contains("\"full_name\":\"Joe Bloggs\""));
        assertFalse(written.contains("\"sidamId\""));
        assertFalse(written.contains("\"knownAs\""));
        assertFalse(written.contains("\"fullName\""));
    }

    @Test
    void userAccessProfileBuilder_loadsSnakeCaseCaseWorkerAndJudicialFixtures() {
        UserRequest userRequest = UserRequest.builder()
                .userIds(List.of("user-1"))
                .build();
        JRDUserRequest jrdUserRequest = JRDUserRequest.builder()
                .sidamIds(Set.of("user-1"))
                .build();

        List<CaseWorkerProfile> caseWorkerProfiles =
                UserAccessProfileBuilder.buildUserProfile(userRequest, "userProfileSample.json");
        List<JudicialProfileV2> judicialProfiles =
                UserAccessProfileBuilder.buildJudicialProfileV2(jrdUserRequest, "judicialProfileSampleV2.json");

        assertEquals("Sam", caseWorkerProfiles.get(0).getFirstName());
        assertEquals("user-1", caseWorkerProfiles.get(0).getId());
        assertEquals("Joe", judicialProfiles.get(0).getKnownAs());
        assertEquals("user-1", judicialProfiles.get(0).getSidamId());
    }

    @Test
    void roleAssignment_keepsCamelCaseContract() throws Exception {
        RoleAssignment assignment = RoleAssignment.builder()
                .actorIdType(ActorIdType.IDAM)
                .actorId("user-1")
                .roleName("tribunal-caseworker")
                .readOnly(false)
                .created(ZonedDateTime.parse("2021-04-01T00:00:00Z"))
                .build();

        String json = BOOT_MAPPER.writeValueAsString(assignment);

        assertTrue(json.contains("\"actorId\":\"user-1\""));
        assertTrue(json.contains("\"roleName\":\"tribunal-caseworker\""));
        assertTrue(json.contains("\"readOnly\":false"));
        assertTrue(json.contains("\"created\":\"2021-04-01T00:00:00Z\""));
        assertFalse(json.contains("\"actor_id\""));
        assertFalse(json.contains("\"role_name\""));

        RoleAssignment decoded = BOOT_MAPPER.readValue(json, RoleAssignment.class);
        assertEquals("user-1", decoded.getActorId());
        assertEquals("tribunal-caseworker", decoded.getRoleName());
        assertFalse(decoded.isReadOnly());
    }

    @Test
    void roleAssignmentRequestResource_usesExplicitJsonPropertyNames() throws Exception {
        RoleAssignmentRequestResource resource = new RoleAssignmentRequestResource(
                AssignmentRequest.builder().build()
        );

        String json = BOOT_MAPPER.writeValueAsString(resource);
        RoleAssignmentRequestResource decoded = BOOT_MAPPER.readValue(
                "{\"roleAssignmentResponse\":{\"roleRequest\":null,\"requestedRoles\":[]}}",
                RoleAssignmentRequestResource.class
        );

        assertTrue(json.contains("\"roleAssignmentResponse\""));
        assertFalse(json.contains("\"roleAssignmentRequest\""));
        assertNotNull(decoded.getRoleAssignmentRequest());
    }

    @Test
    void jrdUserRequest_usesMixedExplicitPropertyNames() throws Exception {
        JRDUserRequest request = JRDUserRequest.builder()
                .ccdServiceNames("IA")
                .objectIds(Set.of("object-1"))
                .sidamIds(Set.of("sidam-1"))
                .build();

        String json = BOOT_MAPPER.writeValueAsString(request);

        assertTrue(json.contains("\"ccdServiceName\":\"IA\""));
        assertTrue(json.contains("\"object_ids\""));
        assertTrue(json.contains("\"sidam_ids\""));
        assertFalse(json.contains("\"ccdServiceNames\""));
        assertFalse(json.contains("\"objectIds\""));
        assertFalse(json.contains("\"sidamIds\""));

        JRDUserRequest decoded = BOOT_MAPPER.readValue(
                "{\"ccdServiceName\":\"IA\",\"object_ids\":[\"object-1\"],\"sidam_ids\":[\"sidam-1\"]}",
                JRDUserRequest.class
        );
        assertEquals("IA", decoded.getCcdServiceNames());
        assertEquals(Set.of("object-1"), decoded.getObjectIds());
        assertEquals(Set.of("sidam-1"), decoded.getSidamIds());
    }

    @Test
    void caseWorkerProfilesResponse_usesSnakeCaseWrapperNames() throws Exception {
        CaseWorkerProfilesResponse response = CaseWorkerProfilesResponse.builder()
                .serviceName("IA")
                .userProfile(CaseWorkerProfile.builder().firstName("Sam").build())
                .build();

        String json = BOOT_MAPPER.writeValueAsString(response);

        assertTrue(json.contains("\"ccd_service_name\":\"IA\""));
        assertTrue(json.contains("\"staff_profile\""));
        assertTrue(json.contains("\"first_name\":\"Sam\""));
        assertFalse(json.contains("\"serviceName\""));
        assertFalse(json.contains("\"userProfile\""));
        assertFalse(json.contains("\"firstName\""));
    }

    @Test
    void organisationInfo_keepsCamelCaseLastUpdatedProperty() throws Exception {
        OrganisationInfo info = OrganisationInfo.builder()
                .organisationIdentifier("org-1")
                .organisationLastUpdated(LocalDateTime.parse("2021-04-28T16:00:49"))
                .build();

        String json = BOOT_MAPPER.writeValueAsString(info);

        assertTrue(json.contains("\"organisationIdentifier\":\"org-1\""));
        assertTrue(json.contains("\"lastUpdated\":\"2021-04-28T16:00:49\""));
        assertFalse(json.contains("\"organisationLastUpdated\""));

        OrganisationInfo decoded = BOOT_MAPPER.readValue(
                "{\"organisationIdentifier\":\"org-1\",\"lastUpdated\":\"2021-04-28T16:00:49\"}",
                OrganisationInfo.class
        );
        assertEquals(LocalDateTime.parse("2021-04-28T16:00:49"), decoded.getOrganisationLastUpdated());
    }

    @Test
    void judicialBooking_keepsCamelCaseDatesAsIsoStrings() throws Exception {
        String json = Files.readString(Paths.get("src/main/resources/judicialBookingSample.json"));

        JudicialBooking booking = JacksonUtils.MAPPER.readValue(json, JudicialBooking.class);

        assertEquals("21334a2b-79ce-44eb-9168-2d49a744be9d", booking.getId());
        assertEquals("21334a2b-79ce-44eb-9168-2d49a744be9c", booking.getUserId());
        assertEquals(ZonedDateTime.parse("2021-12-01T00:00:00Z"), booking.getBeginTime());

        String written = JacksonUtils.MAPPER.writeValueAsString(booking);
        assertTrue(written.contains("\"userId\":\"21334a2b-79ce-44eb-9168-2d49a744be9c\""));
        assertTrue(written.contains("\"beginTime\":\"2021-12-01T00:00:00Z\""));
        assertFalse(written.contains("\"user_id\""));
        assertFalse(written.contains("\"begin_time\""));
    }

    @Test
    void bootMapper_omitsNullFields() throws Exception {
        CaseWorkerProfile profile = CaseWorkerProfile.builder()
                .firstName("Sam")
                .build();

        String json = BOOT_MAPPER.writeValueAsString(profile);

        assertTrue(json.contains("\"first_name\":\"Sam\""));
        assertFalse(json.contains("\"last_name\""));
        assertFalse(json.contains("\"email_id\""));
    }

    @Test
    void bootMapper_decodesIdamUserInfoFromSnakeCaseConstructorNames() throws Exception {
        UserInfo userInfo = BOOT_MAPPER.readValue(
                "{\"uid\":\"user-1\",\"given_name\":\"Ann\",\"family_name\":\"Lee\",\"roles\":[\"caseworker\"]}",
                UserInfo.class
        );

        assertEquals("user-1", userInfo.getUid());
        assertEquals("Ann", userInfo.getGivenName());
        assertEquals("Lee", userInfo.getFamilyName());
        assertEquals(List.of("caseworker"), userInfo.getRoles());
    }

    @Test
    void jacksonUtils_treatsEmptyAccessTypePayloadsAsEmptyObject() throws Exception {
        assertNotNull(JacksonUtils.getRestructuredAccessTypes(""));
        assertEquals(0, JacksonUtils.getRestructuredAccessTypes("[]").getOrganisationProfiles().size());
        assertEquals(0, JacksonUtils.getRestructuredAccessTypes("{  }").getOrganisationProfiles().size());
    }

    private static ObjectMapper productionBootMapper() {
        return JsonMapper.builder()
                .configureForJackson2()
                .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                .constructorDetector(
                        ConstructorDetector.DEFAULT.withAllowImplicitWithDefaultConstructor(false))
                .enable(MapperFeature.DETECT_PARAMETER_NAMES)
                .changeDefaultPropertyInclusion(incl -> incl.withValueInclusion(JsonInclude.Include.NON_NULL))
                .build();
    }
}

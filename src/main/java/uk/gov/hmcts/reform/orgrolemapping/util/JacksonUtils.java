package uk.gov.hmcts.reform.orgrolemapping.util;

import jakarta.inject.Named;
import jakarta.inject.Singleton;
import lombok.SneakyThrows;
import tools.jackson.core.JacksonException;
import tools.jackson.core.json.JsonReadFeature;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.cfg.ConstructorDetector;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.hmcts.reform.orgrolemapping.controller.advice.exception.ServiceException;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.AssignmentRequest;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.CaseWorkerProfile;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.CaseWorkerProfilesResponse;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.JudicialBooking;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.JudicialProfileV2;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.RestructuredAccessTypes;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.RoleAssignmentRequestResource;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.UserAccessType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Named
@Singleton
public class JacksonUtils {

    private JacksonUtils() {
    }

    public static final ObjectMapper MAPPER = JsonMapper.builder()
            .enable(MapperFeature.DEFAULT_VIEW_INCLUSION)
            .enable(JsonReadFeature.ALLOW_UNQUOTED_PROPERTY_NAMES)
            .enable(JsonReadFeature.ALLOW_SINGLE_QUOTES)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
            .constructorDetector(
                    ConstructorDetector.DEFAULT.withAllowImplicitWithDefaultConstructor(false))
            .build();

    @SneakyThrows
    public static String writeValueAsPrettyJson(Object input) {
        return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(input);
    }

    public static Map<String, JsonNode> convertValue(Object from) {
        return MAPPER.convertValue(from, new TypeReference<HashMap<String, JsonNode>>() {
        });
    }

    public static AssignmentRequest readValue(String content) throws JacksonException {
        return MAPPER.readValue(content, new TypeReference<>() {
        });
    }

    public static JsonNode convertObjectIntoJsonNode(Object from) {
        return MAPPER.convertValue(from, JsonNode.class);
    }

    public static TypeReference<HashMap<String, JsonNode>> getHashMapTypeReference() {
        return new TypeReference<>() {
        };
    }

    public static RoleAssignmentRequestResource convertRoleAssignmentResource(Object from) {
        return MAPPER.convertValue(from, new TypeReference<>() {
        });
    }

    public static CaseWorkerProfile convertInCaseWorkerProfile(Object from) {
        return MAPPER.convertValue(from, new TypeReference<>() {
        });
    }

    public static CaseWorkerProfilesResponse convertInCaseWorkerProfileResponse(Object from) {
        return MAPPER.convertValue(from, new TypeReference<>() {
        });
    }

    public static List<CaseWorkerProfilesResponse> convertListInCaseWorkerProfileResponse(List<Object> from) {
        List<CaseWorkerProfilesResponse> caseWorkerProfilesResponses = new ArrayList<>();
        for (Object obj : from) {
            caseWorkerProfilesResponses.add(MAPPER.convertValue(obj, new TypeReference<>() {
            }));
        }

        return caseWorkerProfilesResponses;
    }

    public static JudicialProfileV2 convertInJudicialProfileV2(Object from) {
        return MAPPER.convertValue(from, new TypeReference<>() {
        });
    }

    public static JudicialBooking convertInJudicialBooking(Object from) {
        return MAPPER.convertValue(from, new TypeReference<>() {
        });
    }

    public static RestructuredAccessTypes getRestructuredAccessTypes(String content)
            throws JacksonException {
        // If there is no content then return an empty object.
        if (content == null || content.replace(" ","").replace("[]","").replace("{}","").isEmpty()) {
            return RestructuredAccessTypes.builder()
                    .organisationProfiles(Collections.emptySet())
                    .build();
        }
        return MAPPER.readValue(content, RestructuredAccessTypes.class);
    }

    public static List<UserAccessType> convertUserAccessTypes(String userAccessType) throws JacksonException {
        return Arrays.asList(MAPPER.readValue(userAccessType, UserAccessType[].class));
    }

    public static String convertObjectToString(Object from) {
        try {
            return MAPPER.writeValueAsString(from);
        } catch (JacksonException e) {
            throw new ServiceException("Error occurred when serializing object");
        }
    }

}

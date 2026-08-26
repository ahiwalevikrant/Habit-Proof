package com.habitproof.face;

import com.habitproof.common.AppException;
import com.habitproof.common.ErrorCode;
import com.habitproof.face.dto.ZepIrisInsertResponse;
import com.habitproof.face.dto.ZepIrisSearchResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;

@Component
@Slf4j
public class ZepIrisClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public ZepIrisClient(
            @Value("${app.zepiris.base-url}") String baseUrl,
            @Value("${app.zepiris.timeout-seconds}") int timeoutSeconds) {
        this.baseUrl = baseUrl;
        
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutSeconds * 1000);
        factory.setReadTimeout(timeoutSeconds * 1000);
        this.restTemplate = new RestTemplate(factory);
    }

    public ZepIrisInsertResponse insertFace(String faceId, String tenant, MultipartFile file) {
        // Use upsert to handle both initial registration and updates seamlessly
        String url = baseUrl + "/v1/faces/upsert";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("id", faceId);
        body.add("tenant", tenant);
        try {
            body.add("file", new MultipartFileResource(file));
        } catch (IOException e) {
            throw new AppException(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_FILE, "Failed to read face selfie file");
        }

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<ZepIrisInsertResponse> response = restTemplate.postForEntity(url, requestEntity, ZepIrisInsertResponse.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                ZepIrisInsertResponse res = response.getBody();
                res.setFaceId(faceId);
                res.setSuccess(true);
                return res;
            }
            return ZepIrisInsertResponse.builder().faceId(faceId).success(true).build();
        } catch (HttpStatusCodeException e) {
            if (e.getStatusCode() == HttpStatus.CONFLICT || e.getResponseBodyAsString().contains("already_exists")) {
                log.info("Face {} already exists in ZepIris, returning success", faceId);
                return ZepIrisInsertResponse.builder().faceId(faceId).success(true).message("Face already registered in ZepIris").build();
            }
            log.error("ZepIris HTTP error {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.FACE_ENROLLMENT_FAILED, "ZepIris error: " + e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            log.error("ZepIris service is down or timed out during face insertion", e);
            throw new AppException(HttpStatus.SERVICE_UNAVAILABLE, ErrorCode.FACE_SERVICE_UNAVAILABLE, "ZepIris face service is currently unavailable");
        } catch (Exception e) {
            log.error("Error communicating with ZepIris face insertion", e);
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.FACE_ENROLLMENT_FAILED, "Failed to connect to ZepIris server: " + e.getMessage());
        }
    }

    public void deleteFace(String faceId, String tenant) {
        String url = baseUrl + "/v1/faces/delete?id=" + faceId + "&tenant=" + tenant;
        try {
            restTemplate.delete(url);
            log.info("Successfully deleted face {} from ZepIris", faceId);
        } catch (Exception e) {
            log.warn("Could not delete face {} from ZepIris: {}", faceId, e.getMessage());
        }
    }

    public ZepIrisSearchResponse searchFace(String faceId, String tenant, MultipartFile file, Integer topK, BigDecimal threshold) {
        String url = baseUrl + "/v1/faces/search";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("id", faceId != null ? faceId : "");
        body.add("tenant", tenant);
        if (topK != null) {
            body.add("top_k", topK);
        }
        if (threshold != null) {
            body.add("threshold", threshold.toString());
        }
        try {
            body.add("file", new MultipartFileResource(file));
        } catch (IOException e) {
            throw new AppException(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_FILE, "Failed to read daily check-in file");
        }

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<ZepIrisSearchResponse> response = restTemplate.postForEntity(url, requestEntity, ZepIrisSearchResponse.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.FACE_VERIFICATION_FAILED, 
                    "ZepIris search returned error: " + (response.getBody() != null ? response.getBody().getError() : response.getStatusCode()));
        } catch (ResourceAccessException e) {
            log.error("ZepIris service is down or timed out during face search", e);
            throw new AppException(HttpStatus.SERVICE_UNAVAILABLE, ErrorCode.FACE_SERVICE_UNAVAILABLE, "ZepIris face service is currently unavailable");
        } catch (Exception e) {
            log.error("Error communicating with ZepIris face search", e);
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.FACE_VERIFICATION_FAILED, "Failed to connect to ZepIris server: " + e.getMessage());
        }
    }

    public ZepIrisSearchResponse searchFace(String tenant, MultipartFile file, Integer topK, BigDecimal threshold) {
        return searchFace("", tenant, file, topK, threshold);
    }

    /**
     * Custom ByteArrayResource extension that supplies the correct original filename.
     */
    private static class MultipartFileResource extends ByteArrayResource {
        private final String filename;

        public MultipartFileResource(MultipartFile file) throws IOException {
            super(file.getBytes());
            this.filename = file.getOriginalFilename();
        }

        @Override
        public String getFilename() {
            return this.filename;
        }
    }
}

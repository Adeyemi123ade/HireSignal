package com.hiresignal.infrastructure.cloudinary;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import com.hiresignal.common.exception.HireSignalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Cloudinary service providing all media upload, transformation, and deletion
 * operations used across the HireSignal platform.
 *
 * <p><b>Supported media categories:</b>
 * <ul>
 *   <li>Profile photos — auto-cropped, face-detected, WebP optimized</li>
 *   <li>Identity documents — private/restricted upload with secure delivery</li>
 *   <li>Competency certificates — PDF / image certificates</li>
 *   <li>Video assessments — chunked upload, HLS delivery</li>
 *   <li>Company logos — recruiter profile assets</li>
 * </ul>
 *
 * <p>All uploads are tagged with {@code hiresignal} and category-specific tags
 * for easy asset management and lifecycle policies.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    // ── Folder Structure ──────────────────────────────────────────────────────

    private static final String FOLDER_AVATARS      = "hiresignal/avatars";
    private static final String FOLDER_DOCUMENTS    = "hiresignal/documents";
    private static final String FOLDER_CERTIFICATES = "hiresignal/certificates";
    private static final String FOLDER_VIDEOS       = "hiresignal/videos";
    private static final String FOLDER_LOGOS        = "hiresignal/logos";

    // ── Allowed MIME Types ────────────────────────────────────────────────────

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp", "image/gif"
    );
    private static final Set<String> ALLOWED_DOCUMENT_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "application/pdf"
    );
    private static final Set<String> ALLOWED_VIDEO_TYPES = Set.of(
            "video/mp4", "video/webm", "video/quicktime", "video/avi"
    );

    // ── File Size Limits ──────────────────────────────────────────────────────

    private static final long MAX_IMAGE_SIZE_BYTES    = 5 * 1024 * 1024;   // 5 MB
    private static final long MAX_DOCUMENT_SIZE_BYTES = 10 * 1024 * 1024;  // 10 MB
    private static final long MAX_VIDEO_SIZE_BYTES    = 500 * 1024 * 1024; // 500 MB

    // ═════════════════════════════════════════════════════════════════════════
    //  Profile Avatars
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Uploads a candidate or recruiter profile avatar.
     *
     * <p>Applies automatic face-detection cropping and converts to WebP for optimal delivery.
     *
     * @param file      the uploaded image file
     * @param userId    the owner's UUID (used as the public ID)
     * @return {@link CloudinaryUploadResult} containing secure URL and public ID
     */
    public CloudinaryUploadResult uploadAvatar(MultipartFile file, UUID userId) {
        validateFile(file, ALLOWED_IMAGE_TYPES, MAX_IMAGE_SIZE_BYTES, "Avatar");

        String publicId = "%s/%s".formatted(FOLDER_AVATARS, userId);

        Map<String, Object> params = ObjectUtils.asMap(
                "public_id",        publicId,
                "overwrite",        true,
                "resource_type",    "image",
                "folder",           FOLDER_AVATARS,
                "transformation",   new Transformation()
                        .width(400).height(400).crop("fill").gravity("face")
                        .fetchFormat("webp").quality("auto:good"),
                "tags",             "hiresignal,avatar"
        );

        return doUpload(file, params, "avatar");
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Identity Documents (Private/Restricted)
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Uploads an identity verification document with restricted access.
     *
     * <p>Documents are uploaded with {@code type=private} so they are never
     * publicly accessible without a signed URL.
     *
     * @param file       the document file (image or PDF)
     * @param userId     the candidate's UUID
     * @param docType    document category (e.g., "passport", "national_id", "drivers_license")
     * @return {@link CloudinaryUploadResult}
     */
    public CloudinaryUploadResult uploadIdentityDocument(MultipartFile file, UUID userId, String docType) {
        validateFile(file, ALLOWED_DOCUMENT_TYPES, MAX_DOCUMENT_SIZE_BYTES, "Identity document");

        String publicId = "%s/%s/%s".formatted(FOLDER_DOCUMENTS, userId, docType);

        Map<String, Object> params = ObjectUtils.asMap(
                "public_id",     publicId,
                "overwrite",     true,
                "resource_type", "image",
                "type",          "private",  // Restricted — requires signed URL
                "folder",        FOLDER_DOCUMENTS,
                "tags",          "hiresignal,identity_document"
        );

        return doUpload(file, params, "identity document");
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Competency Certificates
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Uploads a competency certificate (image or PDF).
     *
     * @param file           the certificate file
     * @param candidateId    the candidate's UUID
     * @param certificateId  the certificate's UUID
     * @return {@link CloudinaryUploadResult}
     */
    public CloudinaryUploadResult uploadCertificate(MultipartFile file, UUID candidateId, UUID certificateId) {
        validateFile(file, ALLOWED_DOCUMENT_TYPES, MAX_DOCUMENT_SIZE_BYTES, "Certificate");

        String publicId = "%s/%s/%s".formatted(FOLDER_CERTIFICATES, candidateId, certificateId);
        String resourceType = isPdf(file) ? "raw" : "image";

        Map<String, Object> params = ObjectUtils.asMap(
                "public_id",     publicId,
                "overwrite",     true,
                "resource_type", resourceType,
                "folder",        FOLDER_CERTIFICATES,
                "tags",          "hiresignal,certificate"
        );

        return doUpload(file, params, "certificate");
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Video Assessments (Async — large files)
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Asynchronously uploads a video assessment response.
     *
     * <p>Executed in an async thread pool to avoid blocking request threads during
     * large video uploads. The caller should track the result via a task/notification system.
     *
     * @param file        the video file
     * @param candidateId the candidate's UUID
     * @param sessionId   the assessment session UUID
     * @param questionId  the question UUID (for multi-question video assessments)
     * @return {@link CompletableFuture} resolving to {@link CloudinaryUploadResult}
     */
    @Async("cloudinaryTaskExecutor")
    public CompletableFuture<CloudinaryUploadResult> uploadAssessmentVideo(
            MultipartFile file, UUID candidateId, UUID sessionId, UUID questionId) {
        validateFile(file, ALLOWED_VIDEO_TYPES, MAX_VIDEO_SIZE_BYTES, "Assessment video");

        String publicId = "%s/%s/%s/%s".formatted(FOLDER_VIDEOS, candidateId, sessionId, questionId);

        Map<String, Object> params = ObjectUtils.asMap(
                "public_id",     publicId,
                "overwrite",     true,
                "resource_type", "video",
                "folder",        FOLDER_VIDEOS,
                "eager", new Transformation()
                        .streamingProfile("hd").fetchFormat("m3u8"),  // HLS streaming
                "eager_async",   true,
                "tags",          "hiresignal,assessment_video"
        );

        CloudinaryUploadResult result = doUpload(file, params, "assessment video");
        return CompletableFuture.completedFuture(result);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Company Logos
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Uploads a recruiter's company logo.
     *
     * @param file      the logo image
     * @param companyId the company's UUID
     * @return {@link CloudinaryUploadResult}
     */
    public CloudinaryUploadResult uploadCompanyLogo(MultipartFile file, UUID companyId) {
        validateFile(file, ALLOWED_IMAGE_TYPES, MAX_IMAGE_SIZE_BYTES, "Company logo");

        String publicId = "%s/%s".formatted(FOLDER_LOGOS, companyId);

        Map<String, Object> params = ObjectUtils.asMap(
                "public_id",     publicId,
                "overwrite",     true,
                "resource_type", "image",
                "folder",        FOLDER_LOGOS,
                "transformation", new Transformation()
                        .width(300).height(300).crop("pad").background("white")
                        .fetchFormat("webp").quality("auto:best"),
                "tags",          "hiresignal,company_logo"
        );

        return doUpload(file, params, "company logo");
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Asset Deletion
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Deletes a Cloudinary asset by its public ID.
     *
     * @param publicId     the Cloudinary public ID
     * @param resourceType "image", "video", or "raw"
     */
    public void delete(String publicId, String resourceType) {
        try {
            Map<?, ?> result = cloudinary.uploader().destroy(publicId,
                    ObjectUtils.asMap("resource_type", resourceType));
            log.info("Cloudinary DELETE — publicId={} result={}", publicId, result.get("result"));
        } catch (IOException ex) {
            log.error("Cloudinary DELETE failed — publicId={}: {}", publicId, ex.getMessage(), ex);
            throw new HireSignalException(HttpStatus.INTERNAL_SERVER_ERROR, "CLOUDINARY_DELETE_FAILED",
                    "Failed to delete asset: " + publicId);
        }
    }

    /**
     * Generates a time-limited signed URL for a private asset.
     *
     * @param publicId      the Cloudinary public ID
     * @param expiresInSecs TTL in seconds for the signed URL
     * @return signed delivery URL
     */
    public String generateSignedUrl(String publicId, int expiresInSecs) {
        try {
            long expireAt = System.currentTimeMillis() / 1000L + expiresInSecs;
            return cloudinary.privateDownload(publicId, "jpg",
                    ObjectUtils.asMap("expires_at", expireAt));
        } catch (Exception ex) {
            log.error("Cloudinary signed URL generation failed — publicId={}: {}", publicId, ex.getMessage(), ex);
            throw new HireSignalException(HttpStatus.INTERNAL_SERVER_ERROR, "CLOUDINARY_URL_FAILED",
                    "Failed to generate secure access URL.");
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Internal Helpers
    // ═════════════════════════════════════════════════════════════════════════

    @SuppressWarnings("unchecked")
    private CloudinaryUploadResult doUpload(MultipartFile file, Map<String, Object> params, String label) {
        try {
            log.debug("Cloudinary uploading {} — filename={} size={}B", label,
                    file.getOriginalFilename(), file.getSize());

            Map<String, Object> result = cloudinary.uploader().upload(file.getBytes(), params);

            String secureUrl = (String) result.get("secure_url");
            String publicId  = (String) result.get("public_id");
            String format    = (String) result.getOrDefault("format", "");
            long   bytes     = result.containsKey("bytes") ? ((Number) result.get("bytes")).longValue() : 0L;

            log.info("Cloudinary {} uploaded — publicId={} url={}", label, publicId, secureUrl);

            return CloudinaryUploadResult.builder()
                    .secureUrl(secureUrl)
                    .publicId(publicId)
                    .format(format)
                    .sizeBytes(bytes)
                    .resourceType((String) result.getOrDefault("resource_type", "image"))
                    .build();

        } catch (IOException ex) {
            log.error("Cloudinary {} upload failed — {}", label, ex.getMessage(), ex);
            throw new HireSignalException(HttpStatus.INTERNAL_SERVER_ERROR, "CLOUDINARY_UPLOAD_FAILED",
                    "Failed to upload " + label + ". Please try again.");
        }
    }

    private void validateFile(MultipartFile file, Set<String> allowedTypes,
                               long maxSizeBytes, String label) {
        if (file == null || file.isEmpty()) {
            throw new HireSignalException(HttpStatus.BAD_REQUEST, "FILE_EMPTY",
                    label + " file is empty or missing.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !allowedTypes.contains(contentType.toLowerCase())) {
            throw new HireSignalException(HttpStatus.BAD_REQUEST, "FILE_TYPE_NOT_ALLOWED",
                    "%s type '%s' is not allowed. Allowed: %s".formatted(label, contentType, allowedTypes));
        }

        if (file.getSize() > maxSizeBytes) {
            throw new HireSignalException(HttpStatus.BAD_REQUEST, "FILE_TOO_LARGE",
                    "%s exceeds the %dMB size limit.".formatted(label, maxSizeBytes / (1024 * 1024)));
        }
    }

    private boolean isPdf(MultipartFile file) {
        return "application/pdf".equalsIgnoreCase(file.getContentType());
    }
}

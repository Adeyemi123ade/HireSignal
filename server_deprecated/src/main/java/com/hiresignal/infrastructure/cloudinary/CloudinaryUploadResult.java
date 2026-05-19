package com.hiresignal.infrastructure.cloudinary;

import lombok.Builder;
import lombok.Getter;

/**
 * Immutable result of a Cloudinary upload operation.
 *
 * <p>Returned by all {@link CloudinaryService} upload methods and used to
 * populate entity fields such as {@code avatarUrl}, {@code publicId}, etc.
 */
@Getter
@Builder
public class CloudinaryUploadResult {

    /** HTTPS delivery URL — always use this for rendering in the frontend. */
    private final String secureUrl;

    /** Cloudinary public ID — store this to enable future updates/deletions. */
    private final String publicId;

    /** File format/extension (e.g., "jpg", "webp", "mp4", "pdf"). */
    private final String format;

    /** Uploaded file size in bytes. */
    private final long sizeBytes;

    /** Cloudinary resource type: "image", "video", or "raw". */
    private final String resourceType;
}

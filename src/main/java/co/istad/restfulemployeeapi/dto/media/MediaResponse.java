package co.istad.restfulemployeeapi.dto.media;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record MediaResponse(

        String id,

        String fileName,

        String contentType,

        long size,

        String url,

        LocalDateTime createdAt,

        LocalDateTime updatedAt
) {
}
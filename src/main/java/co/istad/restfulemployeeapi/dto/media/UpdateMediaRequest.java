package co.istad.restfulemployeeapi.dto.media;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateMediaRequest(

        @NotBlank(message = "fileName is required")
        String fileName,

        @NotBlank(message = "contentType is required")
        String contentType,

        @NotNull(message = "size is required")
        @Positive(message = "size must be greater than 0")
        Long size,

        @NotBlank(message = "url is required")
        String url
) {
}

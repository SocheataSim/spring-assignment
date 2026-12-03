package co.istad.restfulemployeeapi.controller;

import co.istad.restfulemployeeapi.dto.media.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.media.MediaResponse;
import co.istad.restfulemployeeapi.dto.media.UpdateMediaRequest;
import co.istad.restfulemployeeapi.service.MediaService;
import co.istad.restfulemployeeapi.utils.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/medias")
public class MediaController {

    private final MediaService mediaService;

    // ---------- file upload

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MediaResponse uploadSingle(@RequestPart("file") MultipartFile file) {
        return mediaService.uploadSingle(file);
    }

    @PostMapping(value = "/multiple", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public List<MediaResponse> uploadMultiple(@RequestPart("file") List<MultipartFile> file) {
        return mediaService.uploadMultiple(file);
    }

    @GetMapping("/name/{name}")
    public MediaResponse getMediaByName(@PathVariable String name) {
        return mediaService.getMediaByName(name);
    }

    // ---------- CRUD ----------

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MediaResponse createMedia(@Valid @RequestBody CreateMediaRequest request) {
        return mediaService.createMedia(request);
    }

    @GetMapping
    public PageResponse<MediaResponse> getAllMedia(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size
    ) {
        return mediaService.getAllMedia(page, size);
    }

    @GetMapping("/{id}")
    public MediaResponse getMediaById(@PathVariable String id) {
        return mediaService.getMediaById(id);
    }

    @PutMapping("/{id}")
    public MediaResponse updateMediaById(@PathVariable String id,
                                         @Valid @RequestBody UpdateMediaRequest request) {
        return mediaService.updateMediaById(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMediaById(@PathVariable String id) {
        mediaService.deleteMediaById(id);
    }
}
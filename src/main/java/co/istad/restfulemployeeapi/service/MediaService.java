package co.istad.restfulemployeeapi.service;

import co.istad.restfulemployeeapi.dto.media.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.media.MediaResponse;
import co.istad.restfulemployeeapi.dto.media.UpdateMediaRequest;
import co.istad.restfulemployeeapi.utils.PageResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MediaService {

    // ---- file upload
    MediaResponse uploadSingle(MultipartFile file);

    List<MediaResponse> uploadMultiple(List<MultipartFile> files);

    MediaResponse getMediaByName(String name);

    // ---- CRUD on media records ----
    MediaResponse createMedia(CreateMediaRequest request);

    PageResponse<MediaResponse> getAllMedia(int page, int size);

    MediaResponse getMediaById(String id);

    MediaResponse updateMediaById(String id, UpdateMediaRequest request);

    void deleteMediaById(String id);
}
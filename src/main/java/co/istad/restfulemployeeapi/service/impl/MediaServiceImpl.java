package co.istad.restfulemployeeapi.service.impl;

import co.istad.restfulemployeeapi.domain.Media;
import co.istad.restfulemployeeapi.dto.media.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.media.MediaResponse;
import co.istad.restfulemployeeapi.dto.media.UpdateMediaRequest;
import co.istad.restfulemployeeapi.mapper.MediaMapper;
import co.istad.restfulemployeeapi.repository.MediaRepository;
import co.istad.restfulemployeeapi.service.MediaService;
import co.istad.restfulemployeeapi.utils.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaServiceImpl implements MediaService {

    private final MediaRepository mediaRepository;
    private final MediaMapper mediaMapper;

    @Value("${media.location}")
    private String mediaLocation;
    @Value("${media.client-url}")
    private String clientUrl;
    @Value("${media.base-url}")
    private String baseUrl;

    private static final Set<String> ALLOWED_TYPE = Set.of("image/jpeg", "image/png");

    // File upload

    @Override
    public MediaResponse uploadSingle(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPE.contains(contentType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Accept only JPG or PNG"
            );
        }

        try {
            String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
            if (extension == null) {
                extension = contentType.equals("image/png") ? "png" : "jpg";
            }
            String newName = UUID.randomUUID() + "." + extension;

            Path uploadPath = uploadDir();
            Files.createDirectories(uploadPath);
            Path target = uploadPath.resolve(newName);

            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            Media media = new Media();
            media.setFileName(newName);
            media.setContentType(contentType);
            media.setSize(Files.size(target));
            media.setUrl(baseUrl + clientUrl + "/" + newName);

            return mediaMapper.toResponse(mediaRepository.save(media));
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to upload media"
            );
        }
    }

    @Override
    public List<MediaResponse> uploadMultiple(List<MultipartFile> files) {
        return files.stream()
                .map(this::uploadSingle)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MediaResponse getMediaByName(String name) {
        return mediaRepository.findFirstByFileName(name)
                .map(mediaMapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Media has not been found"
                ));
    }

    // CRUD on media records

    @Override
    @Transactional
    public MediaResponse createMedia(CreateMediaRequest request) {
        Media media = mediaMapper.fromCreateMediaRequest(request);
        return mediaMapper.toResponse(mediaRepository.save(media));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MediaResponse> getAllMedia(int page, int size) {
        if (page < 0 || size < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page request: page must be >= 0 and size must be >= 1"
            );
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Media> medias = mediaRepository.findAll(pageable);

        return PageResponse.<MediaResponse>builder()
                .content(medias.getContent().stream().map(mediaMapper::toResponse).toList())
                .pageNumber(medias.getNumber())
                .size(medias.getSize())
                .totalElements(medias.getTotalElements())
                .totalPages(medias.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public MediaResponse getMediaById(String id) {
        return mediaMapper.toResponse(getById(id));
    }

    @Override
    @Transactional
    public MediaResponse updateMediaById(String id, UpdateMediaRequest request) {
        Media media = getById(id);
        mediaMapper.updateEntity(media, request);
        return mediaMapper.toResponse(mediaRepository.save(media));
    }

    @Override
    @Transactional
    public void deleteMediaById(String id) {
        Media media = getById(id);
        mediaRepository.delete(media);

        try {
            Files.deleteIfExists(resolveSafely(media.getFileName()));
        } catch (IOException | ResponseStatusException ignored) {
        }
    }


    private Media getById(String id) {
        return mediaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Media has not been found"
                ));
    }

    private Path uploadDir() {
        return Path.of(mediaLocation).toAbsolutePath().normalize();
    }

    /** Resolves a file name inside the upload folder and blocks path traversal like "../". */
    private Path resolveSafely(String name) {
        Path uploadPath = uploadDir();
        Path target = uploadPath.resolve(name).normalize();
        if (!target.startsWith(uploadPath)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid file name"
            );
        }
        return target;
    }
}
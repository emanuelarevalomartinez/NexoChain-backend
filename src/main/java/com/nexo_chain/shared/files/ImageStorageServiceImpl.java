package com.nexo_chain.shared.files;

import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ImageStorageServiceImpl implements ImageStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    private final Path imagesRoot;

    public ImageStorageServiceImpl(
            @Value("${app.files.images-dir:files/images}") String imagesDir
    ) {
        this.imagesRoot = Paths.get(imagesDir).toAbsolutePath().normalize();
    }

    @Override
    public String storeImage(MultipartFile file, ImageFolder folder) {

        if (file == null || file.isEmpty()) {
            throw new ApplicationException(ErrorMessage.IMAGE_REQUIRED, "");
        }

        String contentType = file.getContentType();

        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new ApplicationException(ErrorMessage.IMAGE_INVALID_TYPE, contentType);
        }

        String extension = resolveExtension(file.getOriginalFilename());

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new ApplicationException(ErrorMessage.IMAGE_INVALID_TYPE, extension);
        }

        String generatedName = UUID.randomUUID() + "." + extension;

        try {
            Path targetDirectory = imagesRoot.resolve(folder.getFolderName()).normalize();
            Files.createDirectories(targetDirectory);

            Path targetFile = targetDirectory.resolve(generatedName).normalize();

            if (!targetFile.startsWith(targetDirectory)) {
                throw new ApplicationException(ErrorMessage.IMAGE_FILENAME_INVALID, generatedName);
            }

            file.transferTo(targetFile);
            return generatedName;

        } catch (IOException ex) {
            throw new ApplicationException(ErrorMessage.IMAGE_STORAGE_ERROR, ex);
        }
    }

    @Override
    public Resource loadImage(String fileName, ImageFolder folder) {

        Path filePath = resolveSafePath(fileName, folder);

        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            throw new ApplicationException(ErrorMessage.IMAGE_NOT_FOUND, fileName);
        }

        return new FileSystemResource(filePath);
    }

    @Override
    public void deleteImage(String fileName, ImageFolder folder) {

        if (fileName == null || fileName.isBlank()) {
            return;
        }

        try {
            Files.deleteIfExists(resolveSafePath(fileName, folder));
        } catch (IOException ex) {
            throw new ApplicationException(ErrorMessage.IMAGE_STORAGE_ERROR, ex);
        }
    }

    private Path resolveSafePath(String fileName, ImageFolder folder) {

        if (fileName == null || fileName.isBlank()) {
            throw new ApplicationException(ErrorMessage.IMAGE_NOT_FOUND, fileName);
        }

        String safeName = Paths.get(fileName).getFileName().toString();

        if (!safeName.equals(fileName)) {
            throw new ApplicationException(ErrorMessage.IMAGE_FILENAME_INVALID, fileName);
        }

        Path directory = imagesRoot.resolve(folder.getFolderName()).normalize();
        Path filePath = directory.resolve(safeName).normalize();

        if (!filePath.startsWith(directory)) {
            throw new ApplicationException(ErrorMessage.IMAGE_FILENAME_INVALID, fileName);
        }

        return filePath;
    }

    private String resolveExtension(String originalFilename) {

        String cleaned = StringUtils.cleanPath(originalFilename == null ? "" : originalFilename);
        int lastDot = cleaned.lastIndexOf('.');

        if (lastDot < 0 || lastDot == cleaned.length() - 1) {
            throw new ApplicationException(ErrorMessage.IMAGE_INVALID_TYPE, cleaned);
        }

        return cleaned.substring(lastDot + 1).toLowerCase(Locale.ROOT);
    }
}

package kr.foai.service.storage;

import kr.foai.exception.storage.StorageException;
import kr.foai.exception.storage.StorageFileNotFoundException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import static java.util.Objects.requireNonNull;

@Service
@Slf4j
@Getter
public class LocalStorageService implements StorageService {
    private final String uploadDirectory;

    private final Path uploadPath;

    public LocalStorageService(@Value("${spring.application.storage.upload-dir}") String uploadDirectory) {
        this.uploadDirectory = uploadDirectory;
        this.uploadPath = Paths.get(this.uploadDirectory);
    }

    @Override
    public String store(String path, MultipartFile file) {
        requireNonNull(file);

        if (file.isEmpty()) {
            throw new StorageException("Failed to store empty file.");
        }
        String originalFilename = requireNonNull(file.getOriginalFilename());
        String storedFilename = UUID.randomUUID() + "_" + originalFilename;

        Path relativePath = Paths.get(path).resolve(storedFilename);
        Path destinationFile = this.uploadPath.resolve(relativePath).normalize();

        log.debug("Upload path: {}", this.uploadPath);
        log.debug("Destination file: {}", destinationFile);
        log.debug("Starts with check: {}", destinationFile.startsWith(this.uploadPath));


        if (!destinationFile.startsWith(this.uploadPath)) {
            throw new StorageException(
                    "Cannot store file outside current directory.");
        }

        try {
            Files.createDirectories(destinationFile.getParent());

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile);
            }
        } catch (IOException e) {
            throw new StorageException("Failed to store file.", e);
        }
        return destinationFile.toString();
    }

    @Override
    public Path load(String filename) {
        return uploadPath.resolve(filename);
    }

    @Override
    public Resource loadAsResource(String filename) {
        try {
            Path file = load(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            }
            throw new StorageFileNotFoundException(
                    "Could not read file: " + filename);
        } catch (MalformedURLException e) {
            throw new StorageFileNotFoundException("Could not read file: " + filename, e);
        }
    }

    @Override
    public void delete(String filename) {
        try {
            Path file = load(filename);
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new StorageException("Failed to delete file: " + filename, e);
        }
    }
}

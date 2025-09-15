package kr.foai;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

@SpringBootApplication
public class FoaiApplication {
    @Value("${spring.application.storage.upload-dir}")
    private String uploadDirectory;

    public static void main(String[] args) {
        SpringApplication.run(FoaiApplication.class, args);
    }

    @PostConstruct
    public void init() {
        File directory = new File(uploadDirectory);
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                throw new IllegalStateException("디렉터리 생성에 실패했습니다: " + uploadDirectory);
            }
        }
    }
}

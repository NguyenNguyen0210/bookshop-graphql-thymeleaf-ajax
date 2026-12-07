package com.hcmute.gqlshop;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import com.hcmute.gqlshop.config.MediaDirProperties;
import com.hcmute.gqlshop.service.UploadMediaService;

@SpringBootApplication
@EnableConfigurationProperties(MediaDirProperties.class)
public class GqlShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(GqlShopApplication.class, args);
    }

    @Bean
    CommandLineRunner ensureUploadDir(UploadMediaService uploadMediaService) {
        return args -> uploadMediaService.initDir();
    }
}

package com.hcmute.gqlshop.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.media")
public class MediaDirProperties {
    private String uploadDir = "gql-uploads";
}

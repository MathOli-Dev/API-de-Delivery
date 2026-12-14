package com.matheus.delivery.storage;

import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.BucketAlreadyOwnedByYouException;

@Configuration
class S3Config {

    @Bean
    S3Client s3(@Value("${app.s3.endpoint}") String endpoint, @Value("${app.s3.region}") String regiao,
                @Value("${app.s3.access-key}") String chave, @Value("${app.s3.secret-key}") String segredo) {
        var builder = S3Client.builder().region(Region.of(regiao));
        if (!endpoint.isBlank()) { // S3 local; na AWS usa as credenciais padrão (IAM)
            builder.endpointOverride(URI.create(endpoint))
                    .forcePathStyle(true)
                    .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(chave, segredo)));
        }
        return builder.build();
    }

    @Bean
    @ConditionalOnProperty(name = "app.s3.create-bucket", havingValue = "true")
    ApplicationRunner criarBucket(S3Client s3, @Value("${app.s3.bucket}") String bucket) {
        return args -> {
            try {
                s3.createBucket(b -> b.bucket(bucket));
            } catch (BucketAlreadyOwnedByYouException e) {
                // já existe
            }
        };
    }
}

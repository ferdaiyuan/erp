package com.dajiaoxing.ozonworkbench.modules.file.service;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

    private final MinioClient minioClient;
    private final HttpClient httpClient = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_2)
        .connectTimeout(Duration.ofSeconds(10))
        .build();

    @Value("${app.minio.bucket}")
    private String bucketName;

    /**
     * 从给定的 URL 下载文件并上传到 MinIO。
     *
     * @param sourceUrl 文件源 URL
     * @param objectKeyPrefix 在 MinIO 中的对象键前缀
     * @return 上传后的对象键
     */
    public String downloadAndUpload(String sourceUrl, String objectKeyPrefix) {
        if (StringUtils.isBlank(sourceUrl)) {
            throw new IllegalArgumentException("Source URL cannot be empty.");
        }

        try {
            byte[] fileData = downloadFile(sourceUrl);
            String fileExtension = getFileExtension(sourceUrl, null); // contentType not directly available from downloadFile

            String objectKey = objectKeyPrefix + "/" + UUID.randomUUID() + fileExtension;
            // The uploadFile method expects a folderPath as the last argument
            uploadFile(fileData, objectKey, "application/octet-stream", objectKeyPrefix);

            log.info("Successfully uploaded file from {} to minio://{}/{}", sourceUrl, bucketName, objectKey);
            return objectKey;

        } catch (Exception e) {
            log.error("Failed to process file from URL: {}", sourceUrl, e);
            throw new RuntimeException("Failed to download or upload file.", e);
        }
    }

    /**
     * 上传文件到 MinIO。
     * @param fileData 文件字节数组
     * @param objectKey 存储在 MinIO 中的对象键
     * @param contentType 文件内容类型
     * @param folderPath 文件夹路径
     * @return 上传后的对象键
     * @throws Exception 上传失败
     */
    public String uploadFile(byte[] fileData, String objectKey, String contentType, String folderPath) throws Exception {
        String fullObjectKey = folderPath + "/" + objectKey;
        minioClient.putObject(
            PutObjectArgs.builder()
                .bucket(bucketName)
                .object(fullObjectKey)
                .stream(new ByteArrayInputStream(fileData), fileData.length, -1)
                .contentType(contentType)
                .build());
        log.info("Successfully uploaded file to minio://{}/{}", bucketName, fullObjectKey);
        return fullObjectKey;
    }

    /**
     * 下载指定 URL 列表的图片，打包成 ZIP 文件并上传到 MinIO。
     * @param imageUrls 图片 URL 列表
     * @param zipFileName ZIP 文件名
     * @param folderPath 在 MinIO 中的文件夹路径
     * @return 上传后的 ZIP 文件对象键
     * @throws Exception 下载或上传失败
     */
    public String createZipFromUrlsAndUpload(List<String> imageUrls, String zipFileName, String folderPath) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(bos)) {
            for (String imageUrl : imageUrls) {
                if (StringUtils.isBlank(imageUrl)) {
                    continue;
                }
                try {
                    byte[] imageData = downloadFile(imageUrl);
                    String fileName = extractFileNameFromUrl(imageUrl);
                    if (StringUtils.isBlank(fileName)) {
                        fileName = UUID.randomUUID().toString() + ".jpg"; // Fallback if no filename can be extracted
                    }
                    ZipEntry entry = new ZipEntry(fileName);
                    zos.putNextEntry(entry);
                    zos.write(imageData);
                    zos.closeEntry();
                } catch (Exception e) {
                    log.warn("Failed to download or add image {} to zip: {}", imageUrl, e.getMessage());
                }
            }
        }
        byte[] zipBytes = bos.toByteArray();
        return uploadFile(zipBytes, zipFileName, "application/zip", folderPath);
    }

    private byte[] downloadFile(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).timeout(Duration.ofSeconds(60)).build();
        HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to download file from " + url + ", status code: " + response.statusCode());
        }
        return response.body();
    }

    private String extractFileNameFromUrl(String url) {
        String path = URI.create(url).getPath();
        if (path.contains("/")) {
            return path.substring(path.lastIndexOf('/') + 1);
        }
        return path;
    }

    private String getFileExtension(String url, String contentType) {
        if (StringUtils.isNotBlank(url)) {
            String path = URI.create(url).getPath();
            if (path.contains(".")) {
                String extension = path.substring(path.lastIndexOf('.'));
                if (extension.length() > 1 && extension.length() < 6) {
                    return extension;
                }
            }
        }
        if (StringUtils.isNotBlank(contentType)) {
            if (contentType.startsWith("image/")) {
                String subtype = contentType.substring(6);
                if ("jpeg".equalsIgnoreCase(subtype)) {
                    return ".jpg";
                }
                return "." + subtype;
            }
        }
        return ".jpg"; // 默认扩展名
    }
}
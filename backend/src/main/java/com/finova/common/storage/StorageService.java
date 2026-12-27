package com.finova.common.storage;

import java.io.InputStream;

public interface StorageService {

    String upload(String key, InputStream content, long contentLength, String contentType);

    byte[] download(String key);

    void delete(String key);
}
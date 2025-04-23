package org.datacenter.parsedata.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
/**
 * @author : [dou427]
 * @description : http 请求工具类（电侦）
 */
@Slf4j
public class HttpUtils {
    private static final RestTemplate restTemplate = new RestTemplate();
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 2000;

    public static String get(String url, Map<String, String> headers) {
        return get(url, headers, MAX_RETRIES);
    }

    public static String get(String url, Map<String, String> headers, int retries) {
        Exception lastException = null;
        for (int i = 0; i < retries; i++) {
            try {
                HttpHeaders httpHeaders = new HttpHeaders();
                if (headers != null) {
                    headers.forEach(httpHeaders::add);
                }
                
                HttpEntity<String> entity = new HttpEntity<>(httpHeaders);
                
                ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    String.class
                );
                
                return response.getBody();
                
            } catch (ResourceAccessException e) {
                lastException = e;
                log.warn("Attempt {} failed to connect to {}: {}", (i + 1), url, e.getMessage());
                if (i < retries - 1) {
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            } catch (Exception e) {
                log.error("HTTP GET request failed: {}", e.getMessage(), e);
                return null;
            }
        }
        log.error("HTTP GET request failed after {} retries: {}", retries, lastException.getMessage(), lastException);
        return null;
    }

    public static String post(String url, Object requestBody, Map<String, String> headers) {
        return post(url, requestBody, headers, MAX_RETRIES);
    }

    public static String post(String url, Object requestBody, Map<String, String> headers, int retries) {
        Exception lastException = null;
        for (int i = 0; i < retries; i++) {
            try {
                HttpHeaders httpHeaders = new HttpHeaders();
                if (headers != null) {
                    headers.forEach(httpHeaders::add);
                }
                
                HttpEntity<Object> entity = new HttpEntity<>(requestBody, httpHeaders);
                
                ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
                );
                
                return response.getBody();
                
            } catch (ResourceAccessException e) {
                lastException = e;
                log.warn("Attempt {} failed to connect to {}: {}", (i + 1), url, e.getMessage());
                if (i < retries - 1) {
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            } catch (Exception e) {
                log.error("HTTP POST request failed: {}", e.getMessage(), e);
                return null;
            }
        }
        log.error("HTTP POST request failed after {} retries: {}", retries, lastException != null ? lastException.getMessage() : "Unknown error", lastException);
        return null;
    }

    public static String append(String url, Map<String, String> params, Map<String, String> headers, boolean encode) {
        StringBuilder sb = new StringBuilder(url);
        if (params != null && !params.isEmpty()) {
            sb.append("?");
            params.forEach((k, v) -> sb.append(k).append("=").append(v).append("&"));
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }
} 
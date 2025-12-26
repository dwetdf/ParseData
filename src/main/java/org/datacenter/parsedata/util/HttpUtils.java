package org.datacenter.parsedata.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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

    /**
     * 简单的URL参数拼接方法
     */
    public static String append(String url, Map<String, String> params, Map<String, String> headers, boolean encode) {
        if (params == null || params.isEmpty()) {
            return url;
        }
        
        StringBuilder sb = new StringBuilder(url);
        if (!params.isEmpty()) {
            sb.append("?");
            boolean first = true;
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (!first) {
                    sb.append("&");
                }
                
                String key = entry.getKey();
                String value = entry.getValue();
                
                if (encode) {
                    key = URLEncoder.encode(key, StandardCharsets.UTF_8);
                    value = URLEncoder.encode(value, StandardCharsets.UTF_8);
                }
                
                sb.append(key).append("=").append(value);
                first = false;
            }
        }
        
        return sb.toString();
    }
    
    /**
     * 高级URL构建方法，支持参数重命名和灵活的参数位置
     * @param base 基础URL字符串
     * @param query 查询参数映射
     * @param keys 参数名重映射表（可选）
     * @param fragment 是否添加到fragment部分（true）还是查询字符串（false）
     * @return 构建完成的URL
     */
    public static String appendWithOptions(String base, Map<String, ?> query, Map<String, String> keys, boolean fragment) {
        if (query == null || query.isEmpty()) {
            return base;
        }
        
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(base);
        
        if (fragment) {
            // 构建fragment参数
            StringBuilder fragmentParams = new StringBuilder();
            for (Map.Entry<String, ?> entry : query.entrySet()) {
                if (fragmentParams.length() > 0) {
                    fragmentParams.append("&");
                }
                String paramName = keys != null && keys.containsKey(entry.getKey()) ? 
                    keys.get(entry.getKey()) : entry.getKey();
                fragmentParams.append(paramName).append("=").append(entry.getValue());
            }
            builder.fragment(fragmentParams.toString());
        } else {
            // 构建查询参数
            for (Map.Entry<String, ?> entry : query.entrySet()) {
                String paramName = keys != null && keys.containsKey(entry.getKey()) ? 
                    keys.get(entry.getKey()) : entry.getKey();
                builder.queryParam(paramName, entry.getValue());
            }
        }
        
        return builder.build(true).toUriString();
    }
} 
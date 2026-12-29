package com.d208.cs.common.util.network;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.List;

@Slf4j
public class Get {
    HttpGet httpGet;
    int responseCode;
    String reasonPhrase;
    byte[] responseBody = new byte[0];
    String url;
    Header header;
    Charset charset = Charset.forName("UTF-8");

    public Get(String url) throws IOException {
        this.url = url;
        this.httpGet = new HttpGet(url);
    }

    public Get(String url, Header header) throws IOException {
        this.url = url;
        this.httpGet = new HttpGet(url);

        setHeader(header);
    }

    public String getUrl() {
        return this.url;
    }

    public Get setHeader(Header header) {
        this.header = header;
        return this;
    }

    public Get execute() throws IOException {
        if (header == null) {
            this.header = new Header();
        }

        List<String> keyList = header.getKeyList();
        for (String key: keyList) {
            httpGet.addHeader(key, header.getValue(key));
        }

        // 응답을 모두 읽은 뒤 연결을 닫는다
        try (CloseableHttpClient httpclient = HttpClients.createDefault()) {
            httpclient.execute(httpGet, response -> {
                HttpEntity entity = response.getEntity();
                this.responseCode = response.getCode();
                this.reasonPhrase = response.getReasonPhrase();
                this.responseBody = entity == null ? new byte[0] : EntityUtils.toByteArray(entity);
                return null;
            });
        }
        return this;
    }

    public int getResponseCode() {
        return this.responseCode;
    }

    public String getReasonPhrase() {
        return this.reasonPhrase;
    }

    public String getResult() {
        try(BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(this.responseBody), charset))) {
            String inputLine;
            StringBuffer sb = new StringBuffer();

            while ((inputLine = in.readLine()) != null) {
                sb.append(inputLine);
            }

            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new RuntimeException();
        }
    }
}

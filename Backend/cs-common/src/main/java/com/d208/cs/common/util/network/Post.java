package com.d208.cs.common.util.network;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import com.d208.cs.common.util.HTTPUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
public class Post {
    HttpPost httpPost;
    int responseCode;
    String reasonPhrase;
    byte[] responseBody = new byte[0];
    String url;
    Header header;
    RequestBody requestBody;
    Charset charset = StandardCharsets.UTF_8;

    public Post(String url) throws IOException {
        this.url = url;
        this.httpPost = new HttpPost(url);
    }

    public Post(String url, Header header, RequestBody requestBody) throws IOException {
        this.url = url;
        this.httpPost = new HttpPost(url);

        setHeader(header);
        setRequestBody(requestBody);
    }

    public String getUrl() {
        return this.url;
    }

    public Post setHeader(Header header) {
        this.header = header;
        return this;
    }

    public Post setRequestBody(RequestBody requestBody) {
        this.requestBody = requestBody;
        return this;
    }

    public Post execute() throws IOException {
        if (header == null) {
            this.header = new Header();
        }

        if (header.getParams().size() > 0) {
            // set params
            header.append("Content-Type", HTTPUtils.CONTENT_TYPE_URLENCODED);
            httpPost.setEntity(new UrlEncodedFormEntity(header.getParams(), charset));
        } else {
            // set requestBody
            if (requestBody == null) {
                this.requestBody = new RequestBody();
            }

            StringEntity requestEntity = new StringEntity(requestBody.getRequestBody().toString(), charset);
            httpPost.setEntity(requestEntity);
        }

        // set header
        List<String> keyList = header.getKeyList();
        for (String key: keyList) {
            httpPost.addHeader(key, header.getValue(key));
        }

        // 응답을 모두 읽은 뒤 연결을 닫는다
        try (CloseableHttpClient httpclient = HttpClients.createDefault()) {
            httpclient.execute(httpPost, response -> {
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
        try (BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(this.responseBody), charset))) {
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

    public InputStream getResultInputStream() {
        try {
            if (this.getResponseCode() == HttpStatus.SC_OK) {
                return new ByteArrayInputStream(this.responseBody);
            }

            throw new RuntimeException();
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new RuntimeException();
        }
    }
}

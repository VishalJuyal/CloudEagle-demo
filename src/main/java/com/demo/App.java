package com.demo;

import com.dropbox.core.*;
import com.dropbox.core.v2.DbxClientV2;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class App {

    public static void main(String[] args) throws Exception {

        String CLIENT_ID = "2ti5q4m7buvfyad";
        String CLIENT_SECRET = "2e5klmbmedjoq0r";

        DbxRequestConfig config = new DbxRequestConfig("dropbox-demo");
        DbxAppInfo appInfo = new DbxAppInfo(CLIENT_ID, CLIENT_SECRET);

        DbxWebAuth webAuth = new DbxWebAuth(config, appInfo);

        DbxWebAuth.Request request = DbxWebAuth.newRequestBuilder()
                .withNoRedirect()
                .build();

        System.out.println("1. OPEN THIS URL IN BROWSER:");
        System.out.println(webAuth.authorize(request));

        System.out.println("\n2. Enter the CODE:");
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String code = br.readLine().trim();

        DbxAuthFinish authFinish = webAuth.finishFromCode(code);
        String ACCESS_TOKEN = authFinish.getAccessToken();

        System.out.println("\nACCESS TOKEN:");
        System.out.println(ACCESS_TOKEN);

        // --- Calling Team members list API using HTTP POST ---
        System.out.println("\n---- TEAM MEMBERS ----");

        URL url = new URL("https://api.dropboxapi.com/2/team/members/list");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setDoOutput(true);

        conn.setRequestProperty("Authorization", "Bearer " + ACCESS_TOKEN);
        conn.setRequestProperty("Content-Type", "application/json");

        String body = "{\"limit\": 100}";
        conn.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));

        InputStream responseStream = conn.getInputStream();
        String result = new String(responseStream.readAllBytes(), StandardCharsets.UTF_8);

        System.out.println(result);
    }
}

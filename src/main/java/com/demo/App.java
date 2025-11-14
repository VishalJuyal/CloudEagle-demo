package com.demo;

import com.dropbox.core.*;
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

        System.out.println("\n TEAM MEMBERS");
        System.out.println(makePostRequest(
                "https://api.dropboxapi.com/2/team/members/list",
                ACCESS_TOKEN,
                "{\"limit\":100}"
        ));

        System.out.println("\n SIGN-IN EVENTS");
        System.out.println(makePostRequest(
                "https://api.dropboxapi.com/2/team_log/get_events",
                ACCESS_TOKEN,
                "{\"limit\":10}"
        ));
    }

    private static String makePostRequest(String apiUrl, String token, String body) throws Exception {
        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Authorization", "Bearer " + token);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
        InputStream is = conn.getInputStream();
        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }
}

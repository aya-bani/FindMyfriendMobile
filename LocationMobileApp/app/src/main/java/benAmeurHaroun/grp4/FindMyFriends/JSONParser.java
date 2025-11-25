package benAmeurHaroun.grp4.FindMyFriends;

import android.util.Log;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.BufferedInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;

public class JSONParser {

    private final String charset = "UTF-8";

    public JSONObject makeHttpRequest(String url, String method, HashMap<String, String> params) {

        HttpURLConnection conn = null;
        StringBuilder result = new StringBuilder();
        JSONObject jObj = null;
        StringBuilder sbParams = new StringBuilder();

        // Encoder les paramètres
        if (params != null) {
            int i = 0;
            for (String key : params.keySet()) {
                try {
                    if (i != 0) sbParams.append("&");
                    sbParams.append(key).append("=")
                            .append(URLEncoder.encode(params.get(key), charset));
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                i++;
            }
        }

        try {
            if (method.equalsIgnoreCase("POST")) {
                URL urlObj = new URL(url);
                conn = (HttpURLConnection) urlObj.openConnection();
                conn.setDoOutput(true);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Accept-Charset", charset);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(10000);

                // Envoyer les paramètres
                if (params != null && sbParams.length() > 0) {
                    DataOutputStream wr = new DataOutputStream(conn.getOutputStream());
                    wr.writeBytes(sbParams.toString());
                    wr.flush();
                    wr.close();
                }

            } else if (method.equalsIgnoreCase("GET")) {
                if (sbParams.length() > 0) url += "?" + sbParams.toString();
                URL urlObj = new URL(url);
                conn = (HttpURLConnection) urlObj.openConnection();
                conn.setDoOutput(false);
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept-Charset", charset);
                conn.setConnectTimeout(15000);
                conn.connect();
            }

            // Vérifier le code de réponse HTTP
            int responseCode = conn.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                Log.e("JSON Parser", "HTTP error code: " + responseCode);
                return null;
            }

            // Lire la réponse
            InputStream in = new BufferedInputStream(conn.getInputStream());
            BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            String line;
            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
            reader.close();
            in.close();

            Log.d("JSON Parser", "result: " + result.toString());

            // Convertir en JSON
            if (result.length() > 0) {
                jObj = new JSONObject(result.toString());
            } else {
                Log.e("JSON Parser", "Result is empty");
            }

        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (JSONException e) {
            Log.e("JSON Parser", "Error parsing JSON: " + e.toString());
        } finally {
            if (conn != null) conn.disconnect();
        }

        return jObj;
    }
}

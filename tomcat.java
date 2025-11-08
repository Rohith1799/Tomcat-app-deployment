import java.io.*;
import java.net.*;

public class TomcatDeployer {

    public static void main(String[] args) {
        // Update with your details
        String tomcatUrl = "http://localhost:8080/manager/text/deploy";
        String username = "admin";
        String password = "admin";
        String contextPath = "/myapp";
        String warFilePath = "C:/deploy/myapp.war";

        try {
            // Build the URL with query parameters
            URL url = new URL(tomcatUrl + "?path=" + contextPath + "&update=true");

            // Open connection
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoOutput(true);
            connection.setRequestMethod("PUT");

            // Set basic authentication header
            String auth = username + ":" + password;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            connection.setRequestProperty("Authorization", "Basic " + encodedAuth);

            // Send WAR file
            try (OutputStream os = connection.getOutputStream();
                 FileInputStream fis = new FileInputStream(warFilePath)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
            }

            // Get the response
            int responseCode = connection.getResponseCode();
            System.out.println("Response Code: " + responseCode);

            BufferedReader reader = new BufferedReader(new InputStreamReader(
                    responseCode >= 400 ? connection.getErrorStream() : connection.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

            reader.close();
            connection.disconnect();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

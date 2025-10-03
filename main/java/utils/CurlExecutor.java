package utils;

import java.io.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.JSONObject;


public class CurlExecutor {

    static void createJson(StringBuilder s) {

        JSONObject jsonOutput = new JSONObject(s);

        try (FileWriter fileWriter = new FileWriter("output.json")) {
            fileWriter.write(jsonOutput.toString(4)); // toString(4) for pretty printing with 4-space indent
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public static void executeCurlCommand(String curlCommand) {

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(curlCommand.split(" "));
            //ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.directory(new File("C:/Projects"));
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            // Read the output from the process
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                output.append(line);
            }

            // Wait for the process to complete and get the exit code
            int exitCode = process.waitFor();

            if (exitCode == 0) {

                String jsonResponse = output.toString();
                System.out.println("cURL Response: " + jsonResponse);

                // Parse the JSON response
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode jsonNode = objectMapper.readTree(jsonResponse);

                // Example of accessing data from the JSON
                System.out.println("User ID: " + jsonNode.get("userId").asInt());
                System.out.println("Title: " + jsonNode.get("title").asText());
            } else {
                System.err.println("cURL command failed with exit code: " + exitCode);
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
                String errorLine;
                while ((errorLine = errorReader.readLine()) != null) {
                    System.err.println(errorLine);
                }

            }

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();

        }

    }

}
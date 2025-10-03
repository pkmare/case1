import utils.CurlExecutor;

public class Main {

    public static void main(String[] args) {

        String curlCommand = "curl.exe --ssl-no-revoke -g -L -X GET \"https://api.getpostman.com/collections/48916836-2542110d-0e32-44e9-b467-c1e3d5eb09a5/transformations\" -H \"Content-Type: application/json\" -H \"x-api-key: \" ";
        CurlExecutor.executeCurlCommand(curlCommand);


    }
}

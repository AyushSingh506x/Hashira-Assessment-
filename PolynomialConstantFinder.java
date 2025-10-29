import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import java.io.FileReader;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class PolynomialConstantFinder {
    public static void main(String[] args) {
        try {
            // ✅ Step 1: Accept JSON file path as command-line argument
            String filePath;
            if (args.length > 0) {
                filePath = args[0];
            } else {
                // Default path (optional)
                filePath = "C:\\Users\\Ayush Singh\\Downloads\\input.json";
                System.out.println("⚠️ No file path provided. Using default: " + filePath);
            }

            // ✅ Step 2: Read JSON file (lenient to minor formatting issues)
            JsonReader jsonReader = new JsonReader(new FileReader(filePath));
            jsonReader.setLenient(true);

            JsonObject jsonObject = JsonParser.parseReader(jsonReader).getAsJsonObject();

            // ✅ Step 3: Extract keys
            JsonObject keys = jsonObject.getAsJsonObject("keys");
            int n = keys.get("n").getAsInt();
            int k = keys.get("k").getAsInt();
            int degree = k - 1;

            System.out.println("Total roots (n): " + n);
            System.out.println("Required roots (k): " + k);
            System.out.println("Polynomial degree (m): " + degree);
            System.out.println("--------------------------------------");

            // ✅ Step 4: Decode roots
            List<Double> decodedRoots = new ArrayList<>();

            for (int i = 1; i <= k; i++) {
                String key = String.valueOf(i);
                if (jsonObject.has(key)) {
                    JsonObject rootObj = jsonObject.getAsJsonObject(key);

                    int base = Integer.parseInt(rootObj.get("base").getAsString());
                    String valueStr = rootObj.get("value").getAsString();

                    // decode and compute logarithmic value
                    BigInteger decodedValue = new BigInteger(valueStr, base);
                    double logValue = Math.log(decodedValue.doubleValue()) / Math.log(base);

                    decodedRoots.add(logValue);

                    System.out.printf("Root %d decoded as log_%d(%s) = %.6f%n",
                            i, base, decodedValue.toString(), logValue);
                } else {
                    System.out.printf("⚠️ Root %d not found in JSON.%n", i);
                }
            }

            // ✅ Step 5: Compute constant term
            double product = 1.0;
            for (double r : decodedRoots) {
                product *= r;
            }

            double constantTerm = (degree % 2 == 0) ? product : -product;

            System.out.println("--------------------------------------");
            System.out.printf("Constant term c = %.10f%n", constantTerm);

        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

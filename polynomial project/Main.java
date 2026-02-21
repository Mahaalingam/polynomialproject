import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
import com.google.gson.*;

public class Main {

    // Helper class for fractions
    static class Fraction {
        BigInteger num;
        BigInteger den;

        Fraction(BigInteger n, BigInteger d) {
            num = n;
            den = d;
        }

        Fraction add(Fraction other) {
            BigInteger n = this.num.multiply(other.den).add(this.den.multiply(other.num));
            BigInteger d = this.den.multiply(other.den);
            return new Fraction(n, d);
        }

        Fraction multiply(BigInteger x) {
            return new Fraction(num.multiply(x), den);
        }

        BigInteger toBigInteger() {
            return num.divide(den);
        }
    }

    // Lagrange interpolation at x=0
    static BigInteger constantTerm(List<BigInteger> x, List<BigInteger> y, int k) {
        Fraction result = new Fraction(BigInteger.ZERO, BigInteger.ONE);

        for (int i = 0; i < k; i++) {
            Fraction term = new Fraction(y.get(i), BigInteger.ONE);

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger numerator = x.get(j).negate();
                    BigInteger denominator = x.get(i).subtract(x.get(j));
                    term = new Fraction(term.num.multiply(numerator), term.den.multiply(denominator));
                }
            }

            result = result.add(term);
        }

        return result.toBigInteger();
    }

    public static void main(String[] args) {
        try {
            Gson gson = new Gson();
            FileReader reader = new FileReader("input.json");
            JsonObject jsonObject = gson.fromJson(reader, JsonObject.class);

            for (Map.Entry<String, JsonElement> testCaseEntry : jsonObject.entrySet()) {
                String testCaseName = testCaseEntry.getKey();
                JsonObject testCase = testCaseEntry.getValue().getAsJsonObject();

                System.out.println("=== " + testCaseName + " ===");

                JsonObject keys = testCase.getAsJsonObject("keys");
                int k = keys.get("k").getAsInt();

                List<BigInteger> xValues = new ArrayList<>();
                List<BigInteger> yValues = new ArrayList<>();

                // Take only the first k points
                int index = 0;
                for (Map.Entry<String, JsonElement> entry : testCase.entrySet()) {
                    if (entry.getKey().equals("keys")) continue;
                    if (index >= k) break;

                    JsonObject obj = entry.getValue().getAsJsonObject();
                    int base = Integer.parseInt(obj.get("base").getAsString());
                    String valueStr = obj.get("value").getAsString();
                    BigInteger y = new BigInteger(valueStr, base);

                    xValues.add(BigInteger.valueOf(index)); // Map to 0,1,2,...
                    yValues.add(y);

                    index++;
                }

                BigInteger constant = constantTerm(xValues, yValues, k);
                System.out.println("Constant term = " + constant + "\n");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
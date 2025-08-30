import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import java.io.FileInputStream;
import java.math.BigInteger;
import java.util.*;

public class SecretSharingTest {

    public static void main(String[] args) {
        try{
            FileInputStream fis = new FileInputStream("testcases.json");
            JSONTokener tokener = new JSONTokener(fis);
            JSONArray testcases = new JSONArray(tokener);

        
            for (int t = 0; t < testcases.length(); t++) {
                JSONObject testcase = testcases.getJSONObject(t);

                JSONObject keys = testcase.getJSONObject("keys");
                int n = keys.getInt("n");
                int k = keys.getInt("k");

         
                List<Integer> xVals = new ArrayList<>();
                List<BigInteger> yVals = new ArrayList<>();

                for (String key : testcase.keySet()) {
                    if (key.equals("keys")) continue;
                    JSONObject share = testcase.getJSONObject(key);

                    int base = share.getInt("base");
                    String valueStr = share.getString("value");

                    BigInteger y = new BigInteger(valueStr, base);
                    int x = Integer.parseInt(key);

                    xVals.add(x);
                    yVals.add(y);
                }

                List<Integer> xSubset = xVals.subList(0, k);
                List<BigInteger> ySubset = yVals.subList(0, k);

                BigInteger secret = lagrangeInterpolation(BigInteger.ZERO, xSubset, ySubset);

                System.out.println("Secret for testcase " + (t + 1) + ": " + secret);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private static BigInteger lagrangeInterpolation(BigInteger x, List<Integer> xVals, List<BigInteger> yVals) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < xVals.size(); i++) {
            BigInteger xi = BigInteger.valueOf(xVals.get(i));
            BigInteger yi = yVals.get(i);

            BigInteger term = yi;
            for (int j = 0; j < xVals.size(); j++) {
                if (i == j) continue;

                BigInteger xj = BigInteger.valueOf(xVals.get(j));
            
                BigInteger numerator = x.subtract(xj);
                BigInteger denominator = xi.subtract(xj);

                term = term.multiply(numerator).divide(denominator);
            }
            result = result.add(term);
        }

        return result;
    }
}

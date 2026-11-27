package Carving_Catch.carvingcatch;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class JwtUtil {

    private final byte[] secret;
    private final long expiryMs;

    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.expiry-hours:24}") long hours) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expiryMs = hours * 3600_000L;
    }

    private static String b64(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return b64(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public String create(Long id, String email, String role) {
        String header = b64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        long exp = System.currentTimeMillis() + expiryMs;
        String json = "{\"sub\":\"" + id + "\",\"email\":\"" + email
                + "\",\"role\":\"" + role + "\",\"exp\":" + exp + "}";
        String payload = b64(json.getBytes(StandardCharsets.UTF_8));
        return header + "." + payload + "." + sign(header + "." + payload);
    }

    /** Valid token na role return pannum, illana null. */
    public String verifyAndGetRole(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return null;

            String expected = sign(parts[0] + "." + parts[1]);
            if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) return null;

            String json = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);

            Matcher exp = Pattern.compile("\"exp\":(\\d+)").matcher(json);
            if (!exp.find() || Long.parseLong(exp.group(1)) < System.currentTimeMillis()) return null;

            Matcher role = Pattern.compile("\"role\":\"([^\"]+)\"").matcher(json);
            return role.find() ? role.group(1) : null;
        } catch (Exception e) {
            return null;
        }
    }
    public record Claims(String email, String role) {}

    /** Valid token na Claims return pannum, illana null. */
    public Claims verifyAndGetClaims(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return null;

            String expected = sign(parts[0] + "." + parts[1]);
            if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) return null;

            String json = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);

            Matcher exp = Pattern.compile("\"exp\":(\\d+)").matcher(json);
            if (!exp.find() || Long.parseLong(exp.group(1)) < System.currentTimeMillis()) return null;

            Matcher role = Pattern.compile("\"role\":\"([^\"]+)\"").matcher(json);
            Matcher email = Pattern.compile("\"email\":\"([^\"]+)\"").matcher(json);
            if (!role.find() || !email.find()) return null;

            return new Claims(email.group(1), role.group(1));
        } catch (Exception e) {
            return null;
        }
    }
}

package xyz.rive.aserver;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Enumeration;
import java.util.Map;

public final class Utils {

    private Utils() {

    }

    public final static Class<?> MAIN_CLAZZ = MainApplication.class;
    public final static String MAIN_PKG_SLASH = getPackageSlash(MAIN_CLAZZ);
    private static final String AES_ECB = "AES/ECB/PKCS5Padding";
    private static final String AES_CBC = "AES/CBC/PKCS5Padding";
    private static final String RSA_ECB = "RSA/ECB/PKCS1Padding";
    private static final SecureRandom RANDOM = new SecureRandom();


    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isEmpty(String value) {
        value = trim(value);
        return value.isEmpty()
                || "null".equalsIgnoreCase(value);
    }

    public static int parseInt(String value) {
        try {
           return isEmpty(value) ? -1 : Integer.parseInt(trim(value));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public static long parseLong(String value) {
        try {
            return isEmpty(value) ? -1 : Long.parseLong(trim(value));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }


    public static String getPackage(Class<?> clazz) {
        return clazz.getPackage().getName();
    }

    public static String getPackageSlash(Class<?> clazz) {
        return getPackage(clazz).replaceAll("\\.", "/");
    }

    public static String getCssUrl(String name) {
        return String.format("%s/css/%s.css", MAIN_PKG_SLASH, name);
    }

    public static String getLocalIp() {
        try {
            Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
            while (en.hasMoreElements()) {
                NetworkInterface ni = en.nextElement();
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (!addr.isLoopbackAddress()
                            && addr instanceof java.net.Inet4Address) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static <T> T parseJson(String value, Class<T> clazz) {
        if(value == null) {
            return null;
        }
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(value, clazz);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    public static <T> String stringify(T value) {
        if(value == null) {
            return null;
        }
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.writeValueAsString(value);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static JsonNode json(String value) {
        return json(value, null);
    }

    public static JsonNode json(String value, String path) {
        if(isEmpty(value)) {
            return null;
        }
        path = trim(path);
        ObjectMapper mapper = new ObjectMapper();
        JsonNode node = null;
        try {
            node = mapper.readTree(value);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (node == null) {
            return null;
        }
        if (isEmpty(path) || "/".equals(path)) {
            return node;
        }
        String[] fieldNames = path.split("/");
        for (String name : fieldNames) {
            if (isEmpty(name)) {
                continue ;
            }
            node = node.path(name);
            if (node == null) {
                break ;
            }
        }
        return node;
    }

    public static Tooltip setupTip(Node node, String text) {
        return setupTip(node, text, "#f0f0f0", "#777777", 12);
    }

    public static Tooltip setupTip(Node node, String text, String bgColor, String textColor, int fontSize) {
        Tooltip tooltip = new Tooltip(text);
        tooltip.setMaxWidth(314);
        //#dce9ed
        tooltip.setStyle(String.format("-fx-background-color: %s;"
                        + "-fx-text-fill: %s;"
                        + "-fx-wrap-text: true;"
                        + "-fx-font-size: %s;",
                bgColor, textColor, fontSize));
        Tooltip.install(node, tooltip);
        return tooltip;
    }

    public static String base64(String value) {
        if (isEmpty(value)) {
            return value;
        }
        return Base64.getEncoder().encodeToString(value.getBytes());
    }

    public static String debase64(String value) {
        if (isEmpty(value)) {
            return value;
        }
        return new String(Base64.getDecoder().decode(value.getBytes()));
    }

    public static String md5(String text) {
        if (isEmpty(text)) {
            return text;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(text.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return text;
    }


    // 用于固定密钥
    public static SecretKey createAesKeyFromBytes(byte[] keyBytes) {
        if (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32) {
            throw new IllegalArgumentException("密钥长度必须为16、24或32字节（对应AES-128/192/256）");
        }
        return new SecretKeySpec(keyBytes, "AES");
    }

    public static String aesEncrypt(String text, SecretKey secretKey) {
        try {
            Cipher cipher = Cipher.getInstance(AES_ECB);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encrypted = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(encrypted);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String aesEncrypt(String text, String secretKey) {
        try {
             return aesEncrypt(text, createAesKeyFromBytes(secretKey.getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String aesEncryptBase64(String plainText, String key, String iv) {
        try {
            Cipher cipher = Cipher.getInstance(AES_CBC);
            SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes());
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return bytesToBase64(encrypted);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String aesDecrypt(String text, SecretKey secretKey) {
        try{
            Cipher cipher = Cipher.getInstance(AES_ECB);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(text));
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String aesDecrypt(String text, String secretKey) {
        try {
            return aesDecrypt(text, createAesKeyFromBytes(secretKey.getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static PublicKey loadRsaPublicKey(String publicKey) throws Exception {
        // 移除 PEM 格式的头尾（如果存在）、空白字符（换行、空格等）
        String publicKeyPEM = publicKey
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        byte[] keyBytes = Base64.getDecoder().decode(publicKeyPEM);

        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(spec);
    }

    public static String rsaEncrypt(String text, PublicKey publicKey) {
        try {
            Cipher cipher = Cipher.getInstance(RSA_ECB);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] encrypted = cipher.doFinal(text.getBytes());
            return bytesToBase64(encrypted);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String rsaEncrypt(String text, String publicKey) {
        try {
            return rsaEncrypt(text, loadRsaPublicKey(publicKey));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String rsaEncrypt(String src, String publicKey, String modulus) {
        src = trim(src);

        byte[] srcBytes = src.getBytes(StandardCharsets.UTF_8);
        String hexStr = bytesToHex(srcBytes);
        BigInteger s = new BigInteger(hexStr, 16);

        BigInteger k = new BigInteger(publicKey, 16);
        BigInteger m = new BigInteger(modulus, 16);

        //模幂: s^k mod m
        BigInteger cipher = s.modPow(k, m);

        String hexCipher = cipher.toString(16).toLowerCase();
        return padLeft(hexCipher, 256, '0');
    }

    private static String padLeft(String str, int length, char padChar) {
        if (str.length() >= length) {
            return str;
        }
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length - str.length(); i++) {
            sb.append(padChar);
        }
        sb.append(str);
        return sb.toString();
    }


    public static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b)); // 小写 hex
            // 或用 %02X 表示大写：sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    public static String bytesToBase64(byte[] src) {
        return Base64.getEncoder().encodeToString(src);
    }

    public static String qstringify(Map<String, Object> params) {
        if(params == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (String key : params.keySet()) {
            builder.append(String.format("%s=%s&", key, String.valueOf(params.get(key))));
        }
        String value = builder.toString();
        return value.endsWith("&") ? value.substring(0, value.length() - 1) : value;
    }

    public static String randomText(String choice, int length) {
        if (isEmpty(choice) || length < 1) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(length);
            builder.append(choice.charAt(index));
        }
        return trim(builder.toString());
    }

    public static String reverse(String src) {
        return new StringBuilder(src).reverse().toString();
    }

}

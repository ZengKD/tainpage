public class GeneratePassword {
    public static void main(String[] args) {
        String password = "123456";
        int rounds = 10;
        String salt = generateSalt(rounds);
        String hash = bcrypt(password, salt);
        System.out.println(hash);
    }
    
    private static String generateSalt(int rounds) {
        StringBuilder sb = new StringBuilder();
        sb.append("$2a$");
        if (rounds < 10) sb.append("0");
        sb.append(rounds);
        sb.append("$");
        byte[] salt = new byte[16];
        java.security.SecureRandom random = new java.security.SecureRandom();
        random.nextBytes(salt);
        sb.append(base64Encode(salt));
        return sb.toString();
    }
    
    private static String base64Encode(byte[] data) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < data.length; i += 3) {
            int b1 = data[i] & 0xFF;
            int b2 = (i + 1 < data.length) ? data[i + 1] & 0xFF : 0;
            int b3 = (i + 2 < data.length) ? data[i + 2] & 0xFF : 0;
            int c1 = b1 >> 2;
            int c2 = ((b1 & 0x03) << 4) | (b2 >> 4);
            int c3 = ((b2 & 0x0F) << 2) | (b3 >> 6);
            int c4 = b3 & 0x3F;
            sb.append(encodeChar(c1));
            sb.append(encodeChar(c2));
            sb.append(i + 1 < data.length ? encodeChar(c3) : '=');
            sb.append(i + 2 < data.length ? encodeChar(c4) : '=');
        }
        return sb.toString();
    }
    
    private static char encodeChar(int c) {
        if (c < 26) return (char) ('A' + c);
        if (c < 52) return (char) ('a' + (c - 26));
        if (c < 62) return (char) ('0' + (c - 52));
        if (c == 62) return '+';
        return '/';
    }
    
    private static String bcrypt(String password, String salt) {
        try {
            Class<?> clazz = Class.forName("org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder");
            Object encoder = clazz.getConstructor().newInstance();
            java.lang.reflect.Method method = clazz.getMethod("encode", String.class);
            return (String) method.invoke(encoder, password);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
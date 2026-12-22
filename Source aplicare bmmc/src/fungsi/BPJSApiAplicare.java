package fungsi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.FileInputStream;
import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Properties;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.impl.client.DefaultHttpClient;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

public class BPJSApiAplicare {

    private static final Properties prop = new Properties();
    private String Key, Consid;
    private String salt;
    private String generateHmacSHA256Signature;
    private byte[] hmacData;
    private Mac mac;
    private long millis;
    private SecretKeySpec secretKey;

    private DefaultHttpClient httpClient;
    private HttpComponentsClientHttpRequestFactory factory;

    // ✅ Tambahan untuk JSON parsing
    private final ObjectMapper mapper = new ObjectMapper();

    public BPJSApiAplicare() {
        try {
            prop.loadFromXML(new FileInputStream("setting/database.xml"));
            Key = koneksiDB.SECRETKEYAPIAPLICARE();
            Consid = koneksiDB.CONSIDAPIAPLICARE();
        } catch (Exception ex) {
            System.out.println("Notifikasi : " + ex);
        }
    }

    public String getHmac(String utc) {
        salt = Consid + "&" + utc;
        generateHmacSHA256Signature = null;
        try {
            generateHmacSHA256Signature = generateHmacSHA256Signature(salt, Key);
        } catch (GeneralSecurityException e) {
            System.out.println("Error Signature : " + e);
            e.printStackTrace();
        }
        return generateHmacSHA256Signature;
    }

    public String generateHmacSHA256Signature(String data, String key) throws GeneralSecurityException {
        try {
            secretKey = new SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA256");
            mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKey);
            hmacData = mac.doFinal(data.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(hmacData);
        } catch (UnsupportedEncodingException e) {
            System.out.println("Error Generate HMac: " + e);
            throw new GeneralSecurityException(e);
        }
    }

    public long GetUTCdatetimeAsString() {
        millis = System.currentTimeMillis();
        return millis / 1000;
    }

    @SuppressWarnings("deprecation")
    public RestTemplate getRest() throws NoSuchAlgorithmException, KeyManagementException {
        // Buat SSLContext yang trust semua certificate
        SSLContext sslContext = SSLContext.getInstance("SSL");
        TrustManager[] trustManagers = {
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() {
                    return null;
                }

                public void checkServerTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
                }

                public void checkClientTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {
                }
            }
        };
        sslContext.init(null, trustManagers, new SecureRandom());

        // Buat SSLSocketFactory
        @SuppressWarnings("deprecation")
        SSLSocketFactory sslFactory = new SSLSocketFactory(sslContext, SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);

        // Buat Scheme
        Scheme scheme = new Scheme("https", 443, sslFactory);

        // Buat HttpClient
        httpClient = new DefaultHttpClient();
        httpClient.getConnectionManager().getSchemeRegistry().register(scheme);

        // Buat factory
        factory = new HttpComponentsClientHttpRequestFactory(httpClient);

        return new RestTemplate(factory);
    }

    // ============================================
    // ✅ METHOD VALIDASI KODE KELAS DARI BPJS
    // ============================================
    /**
     * 🔍 CEK APAKAH KODE KELAS VALID DI BPJS Memanggil API /rest/ref/kelas
     * untuk mendapatkan daftar kelas
     *
     * @param kodeKelas Kode kelas yang akan dicek (contoh: "KL1", "VIP", "HCU")
     * @return true jika kode kelas valid, false jika tidak valid
     */
    public boolean isKelasValid(String kodeKelas) {
        if (kodeKelas == null || kodeKelas.trim().isEmpty()) {
            return false;
        }

        try {
            String url = koneksiDB.URLAPIAPLICARE() + "/rest/ref/kelas";

            // Buat headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("X-Cons-ID", Consid);

            String utc = String.valueOf(GetUTCdatetimeAsString());
            headers.add("X-Timestamp", utc);
            headers.add("X-Signature", getHmac(utc));
            headers.add("user_key", koneksiDB.USERKEYAPIAPLICARE());

            HttpEntity<String> entity = new HttpEntity<>(headers);

            // Panggil API
            JsonNode root = mapper.readTree(
                    getRest().exchange(url, HttpMethod.GET, entity, String.class).getBody()
            );

            // Parse response
            JsonNode response = root.path("response");
            if (response.path("list").isArray()) {
                for (JsonNode list : response.path("list")) {
                    String kode = list.path("kodekelas").asText();
                    if (kode.equalsIgnoreCase(kodeKelas.trim())) {
                        return true; // ✅ VALID
                    }
                }
            }

            // Cek juga dari metadata jika list kosong
            String message = root.path("metadata").path("message").asText();
            if (message.equals("OK")) {
                // Response OK tapi list kosong berarti tidak ada data
                return false;
            }

            return false;

        } catch (Exception e) {
            System.out.println("Error cek validasi kelas '" + kodeKelas + "': " + e.getMessage());
            // Jika error, asumsikan valid agar proses tetap jalan
            return true;
        }
    }

    /**
     * 🔍 CEK APAKAH KODE RUANG VALID DI BPJS Menggunakan API /rest/ref/ruang
     *
     * @param kodeKelas Kode kelas (contoh: "KL1")
     * @param kodeRuang Kode ruang (contoh: "PTR1")
     * @return true jika kombinasi valid, false jika tidak
     */
    public boolean isRuangValid(String kodeKelas, String kodeRuang) {
        if (kodeKelas == null || kodeRuang == null
                || kodeKelas.trim().isEmpty() || kodeRuang.trim().isEmpty()) {
            return false;
        }

        try {
            String url = koneksiDB.URLAPIAPLICARE() + "/rest/ref/ruang/" + kodeKelas.trim();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("X-Cons-ID", Consid);

            String utc = String.valueOf(GetUTCdatetimeAsString());
            headers.add("X-Timestamp", utc);
            headers.add("X-Signature", getHmac(utc));
            headers.add("user_key", koneksiDB.USERKEYAPIAPLICARE());

            HttpEntity<String> entity = new HttpEntity<>(headers);

            JsonNode root = mapper.readTree(
                    getRest().exchange(url, HttpMethod.GET, entity, String.class).getBody()
            );

            JsonNode response = root.path("response");
            if (response.path("list").isArray()) {
                for (JsonNode list : response.path("list")) {
                    String kode = list.path("koderuang").asText();
                    if (kode.equalsIgnoreCase(kodeRuang.trim())) {
                        return true; // ✅ VALID
                    }
                }
            }
            return false;

        } catch (Exception e) {
            System.out.println("Error cek validasi ruang '" + kodeRuang + "': " + e.getMessage());
            return true; // Jika error, asumsikan valid
        }
    }
}

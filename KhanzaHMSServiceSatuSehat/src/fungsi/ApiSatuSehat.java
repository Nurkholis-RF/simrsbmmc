package fungsi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

public class ApiSatuSehat {
    private static final int MAX_ATTEMPTS=3;
    private static final long DEFAULT_TOKEN_LIFETIME_SECONDS=300;
    private static final long TOKEN_REFRESH_MARGIN_SECONDS=60;

    private final String key;
    private final String clientid;
    private final String urlauth;
    private final ObjectMapper mapper=new ObjectMapper();
    private volatile String token="";
    private volatile long tokenExpiresAtMillis=0;
    private volatile RestTemplate rest;
    private ApiBPJSAesKeySpec mykey;
    private long millis;

    public ApiSatuSehat(){
        key=koneksiDB.SECRETKEYSATUSEHAT();
        clientid=koneksiDB.CLIENTIDSATUSEHAT();
        urlauth=koneksiDB.URLAUTHSATUSEHAT();
    }

    public synchronized String TokenSatuSehat(){
        long now=System.currentTimeMillis();
        if(!token.isEmpty()&&now<tokenExpiresAtMillis){
            return token;
        }

        try{
            HttpHeaders headers=new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            String credentials="client_id="+encode(clientid)+"&client_secret="+encode(key);
            ResponseEntity<String> response=getRest().exchange(
                    urlauth+"/accesstoken?grant_type=client_credentials",
                    HttpMethod.POST,new HttpEntity<String>(credentials,headers),String.class);
            JsonNode result=mapper.readTree(response.getBody());
            String issuedToken=result.path("access_token").asText();
            if(issuedToken.trim().isEmpty()){
                throw new IllegalStateException("Respons token SATUSEHAT tidak memuat access_token.");
            }
            long expiresIn=result.path("expires_in").asLong(DEFAULT_TOKEN_LIFETIME_SECONDS);
            long usableSeconds=Math.max(1,expiresIn-TOKEN_REFRESH_MARGIN_SECONDS);
            token=issuedToken;
            tokenExpiresAtMillis=System.currentTimeMillis()+TimeUnit.SECONDS.toMillis(usableSeconds);
            return token;
        }catch(Exception e){
            token="";
            tokenExpiresAtMillis=0;
            throw new IllegalStateException("Gagal memperoleh token SATUSEHAT: "+e.getMessage(),e);
        }
    }

    public long GetUTCdatetimeAsString(){
        millis=System.currentTimeMillis();
        return millis/1000;
    }

    public String Decrypt(String data,String utc)throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException {
        System.out.println(data);
        mykey=ApiBPJSEnc.generateKey(clientid+key+utc);
        data=ApiBPJSEnc.decrypt(data,mykey.getKey(),mykey.getIv());
        data=ApiBPJSLZString.decompressFromEncodedURIComponent(data);
        System.out.println(data);
        return data;
    }

    public RestTemplate getRest(){
        RestTemplate current=rest;
        if(current==null){
            synchronized(this){
                current=rest;
                if(current==null){
                    SimpleClientHttpRequestFactory factory=new SimpleClientHttpRequestFactory();
                    factory.setConnectTimeout(15000);
                    factory.setReadTimeout(30000);
                    current=new RetryingRestTemplate(factory);
                    rest=current;
                }
            }
        }
        return current;
    }

    private synchronized void invalidateToken(){
        token="";
        tokenExpiresAtMillis=0;
    }

    private static String encode(String value)throws UnsupportedEncodingException{
        return URLEncoder.encode(value==null?"":value,"UTF-8");
    }

    private static HttpEntity<?> copyWithHeaders(HttpEntity<?> entity,HttpHeaders headers){
        return new HttpEntity<Object>(entity==null?null:entity.getBody(),headers);
    }

    private String conditionalCreateHeader(HttpEntity<?> entity){
        if(entity==null||!(entity.getBody() instanceof String)){
            return "";
        }
        try{
            JsonNode identifiers=mapper.readTree((String)entity.getBody()).path("identifier");
            if(!identifiers.isArray()){
                return "";
            }
            for(JsonNode identifier:identifiers){
                String system=identifier.path("system").asText();
                String value=identifier.path("value").asText();
                if(!system.trim().isEmpty()&&!value.trim().isEmpty()){
                    return "identifier="+encode(system).replace("+","%20")+"%7C"+
                            encode(value).replace("+","%20");
                }
            }
        }catch(Exception e){
            throw new IllegalArgumentException("Tidak dapat membaca identifier FHIR untuk retry yang aman.",e);
        }
        return "";
    }

    private boolean isTokenRequest(String url){
        return url!=null&&url.startsWith(urlauth+"/accesstoken");
    }

    private static String endpointName(String url){
        if(url==null){
            return "(URL tidak tersedia)";
        }
        int queryIndex=url.indexOf('?');
        return queryIndex<0?url:url.substring(0,queryIndex);
    }

    private static boolean isRetryableMethod(HttpMethod method){
        return method==HttpMethod.GET||method==HttpMethod.PUT||method==HttpMethod.DELETE||
                method==HttpMethod.HEAD||method==HttpMethod.OPTIONS;
    }

    private static boolean isTransientStatus(int status){
        return status==408||status==429||status==500||status==502||status==503||status==504;
    }

    private static long retryDelayMillis(int attempt,HttpStatusCodeException error){
        String retryAfter=error.getResponseHeaders()==null?null:error.getResponseHeaders().getFirst("Retry-After");
        if(retryAfter!=null){
            try{
                return Math.min(10L,Math.max(0L,Long.parseLong(retryAfter.trim())))*1000L;
            }catch(NumberFormatException e){
                try{
                    long delay=ZonedDateTime.parse(retryAfter,DateTimeFormatter.RFC_1123_DATE_TIME)
                            .toInstant().toEpochMilli()-System.currentTimeMillis();
                    return Math.min(10000L,Math.max(0L,delay));
                }catch(DateTimeParseException ignored){
                    // Invalid Retry-After falls back to bounded exponential backoff.
                }
            }
        }
        return Math.min(10000L,1000L<<(attempt-1));
    }

    private static void waitBeforeRetry(long delayMillis,String url,int attempt){
        System.err.println("SATUSEHAT: percobaan ulang "+attempt+" untuk "+url+
                " setelah "+delayMillis+" ms.");
        try{
            Thread.sleep(delayMillis);
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            throw new RestClientException("Retry SATUSEHAT dibatalkan untuk "+url,e);
        }
    }

    private final class RetryingRestTemplate extends RestTemplate {
        private RetryingRestTemplate(SimpleClientHttpRequestFactory factory){
            super(factory);
        }

        @Override
        public <T> ResponseEntity<T> exchange(String url,HttpMethod method,HttpEntity<?> requestEntity,
                Class<T> responseType,Object... uriVariables)throws RestClientException {
            HttpHeaders headers=new HttpHeaders();
            if(requestEntity!=null){
                headers.putAll(requestEntity.getHeaders());
            }
            HttpEntity<?> entity=copyWithHeaders(requestEntity,headers);
            boolean tokenRequest=isTokenRequest(url);
            String conditionalCreate=method==HttpMethod.POST&&!tokenRequest?
                    conditionalCreateHeader(entity):"";
            if(!conditionalCreate.isEmpty()&&!headers.containsKey("If-None-Exist")){
                headers.set("If-None-Exist",conditionalCreate);
                entity=copyWithHeaders(entity,headers);
            }

            boolean retryable=isRetryableMethod(method)||!conditionalCreate.isEmpty()||
                    tokenRequest;
            boolean retriedAuthorization=false;
            int attempt=0;
            while(true){
                attempt++;
                try{
                    return super.exchange(url,method,entity,responseType,uriVariables);
                }catch(HttpStatusCodeException e){
                    int status=e.getStatusCode().value();
                    if(status==401&&!retriedAuthorization&&
                            !tokenRequest){
                        invalidateToken();
                        headers=new HttpHeaders();
                        headers.putAll(entity.getHeaders());
                        headers.set("Authorization","Bearer "+TokenSatuSehat());
                        entity=copyWithHeaders(entity,headers);
                        retriedAuthorization=true;
                        System.err.println("SATUSEHAT: token ditolak; memperbarui token untuk "+
                                endpointName(url)+".");
                        continue;
                    }
                    if((retryable||status==429)&&attempt<MAX_ATTEMPTS&&isTransientStatus(status)){
                        waitBeforeRetry(retryDelayMillis(attempt,e),endpointName(url),attempt);
                        continue;
                    }
                    if(attempt<MAX_ATTEMPTS&&isTransientStatus(status)&&!retryable){
                        System.err.println("SATUSEHAT: POST tanpa identifier tidak diulang untuk mencegah duplikasi; "+
                                "HTTP "+status+" pada "+endpointName(url)+".");
                    }
                    throw e;
                }catch(ResourceAccessException e){
                    if(retryable&&attempt<MAX_ATTEMPTS){
                        waitBeforeRetry(Math.min(10000L,1000L<<(attempt-1)),endpointName(url),attempt);
                        continue;
                    }
                    throw e;
                }
            }
        }
    }
}

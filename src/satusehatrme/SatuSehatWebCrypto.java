package satusehatrme;

import java.net.URI;
import java.security.AlgorithmParameters;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPrivateKeySpec;
import java.security.spec.ECPublicKeySpec;
import java.security.spec.ECPoint;
import java.util.Base64;
import java.util.Locale;
import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

public final class SatuSehatWebCrypto {
    private static final String BRIDGE_NAME = "satusehatCrypto";
    private static final String SHIM =
            "(function(){\n"
            + "var c=window.crypto,b=window.satusehatCrypto;\n"
            + "if(!c||!c.getRandomValues)throw new Error('secure random API is unavailable');\n"
            + "if(c.subtle)return;\n"
            + "if(!b)throw new Error('native bridge is unavailable');\n"
            + "if(typeof WeakMap!=='function')throw new Error('secure key storage is unavailable');\n"
            + "function bytes(v){if(v instanceof ArrayBuffer)return new Uint8Array(v);"
            + "if(v&&v.buffer instanceof ArrayBuffer)return new Uint8Array(v.buffer,v.byteOffset||0,v.byteLength);"
            + "throw new TypeError('expected BufferSource');}\n"
            + "function enc(v){var a=bytes(v),s='',i;for(i=0;i<a.length;i+=8192)"
            + "s+=String.fromCharCode.apply(null,a.subarray(i,i+8192));"
            + "return btoa(s).replace(/\\+/g,'-').replace(/\\//g,'_').replace(/=+$/,'');}\n"
            + "function dec(s){s=String(s).replace(/-/g,'+').replace(/_/g,'/');"
            + "while(s.length%4)s+='=';var t=atob(s),a=new Uint8Array(t.length),i;"
            + "for(i=0;i<t.length;i++)a[i]=t.charCodeAt(i);return a;}\n"
            + "function buf(a){return a.buffer.slice(a.byteOffset,a.byteOffset+a.byteLength);}\n"
            + "function name(a){return typeof a==='string'?a:a.name;}\n"
            + "function hashName(a){var h=a&&a.hash;return typeof h==='string'?h:h&&h.name;}\n"
            + "function curveSize(c){if(c==='P-256')return 32;if(c==='P-384')return 48;"
            + "throw new Error('unsupported ECDH curve: '+c);}\n"
            + "var keyData=new WeakMap();"
            + "function key(type,algorithm,extractable,usages,data){var u=(usages||[]).slice(),k;"
            + "if(algorithm.hash)Object.freeze(algorithm.hash);Object.freeze(algorithm);Object.freeze(u);"
            + "k={type:type,algorithm:algorithm,extractable:!!extractable,usages:u};"
            + "keyData.set(k,data);return Object.freeze(k);}\n"
            + "function secret(a,e,u,data){var n=name(a),alg={name:n};"
            + "if(a&&a.hash)alg.hash={name:hashName(a)};"
            + "if(n==='HMAC')alg.length=a.length||data.length*8;"
            + "if(n==='AES-GCM')alg.length=data.length*8;"
            + "return key('secret',alg,e,u,{bytes:data});}\n"
            + "function ecKey(a,e,u,d,x,y){return key(d?'private':'public',"
            + "{name:'ECDH',namedCurve:a.namedCurve},e,u,{curve:a.namedCurve,d:d,x:x,y:y});}\n"
            + "function reject(e){return Promise.reject(e instanceof Error?e:new Error(String(e)));}\n"
            + "var s={};\n"
            + "s.digest=function(a,data){try{return Promise.resolve(buf(dec(b.digest(name(a),enc(data)))));}"
            + "catch(e){return reject(e);}};\n"
            + "s.generateKey=function(a,e,u){try{var n=name(a),r;"
            + "if(n==='ECDH'){r=String(b.generateEc(a.namedCurve)).split('.');"
            + "if(r.length!==3)throw new Error('invalid EC key response');"
            + "return Promise.resolve({privateKey:ecKey(a,e,u,r[0],r[1],r[2]),"
            + "publicKey:ecKey(a,true,[],null,r[1],r[2])});}"
            + "if(n==='AES-GCM'){if(a.length!==128&&a.length!==192&&a.length!==256)"
            + "throw new Error('invalid AES key length');"
            + "var raw=new Uint8Array(a.length/8);c.getRandomValues(raw);"
            + "return Promise.resolve(secret(a,e,u,raw));}"
            + "throw new Error('unsupported generateKey algorithm: '+n);"
            + "}catch(x){return reject(x);}};\n"
            + "s.importKey=function(format,data,a,e,u){try{var n=name(a),raw;"
            + "if(n==='ECDH'){var size=curveSize(a.namedCurve),d=null,x,y;"
            + "if(format==='raw'){raw=bytes(data);if(raw.length!==2*size+1||raw[0]!==4)"
            + "throw new Error('invalid raw EC public key');"
            + "x=enc(raw.subarray(1,1+size));y=enc(raw.subarray(1+size));}"
            + "else if(format==='jwk'){if(!data||data.kty!=='EC'||data.crv!==a.namedCurve||!data.x||!data.y)"
            + "throw new Error('invalid EC JWK');d=data.d||null;x=data.x;y=data.y;}"
            + "else throw new Error('unsupported EC key format: '+format);"
            + "return Promise.resolve(ecKey(a,e,u,d,x,y));}"
            + "if(format==='raw')raw=bytes(data);"
            + "else if(format==='jwk'&&data&&data.kty==='oct')raw=dec(data.k);"
            + "else throw new Error('unsupported secret key format: '+format);"
            + "if(n==='AES-GCM'&&raw.length!==16&&raw.length!==24&&raw.length!==32)"
            + "throw new Error('invalid AES key length');"
            + "if(n!=='AES-GCM'&&n!=='HMAC'&&n!=='HKDF')"
            + "throw new Error('unsupported importKey algorithm: '+n);"
            + "return Promise.resolve(secret(a,e,u,raw));"
            + "}catch(x){return reject(x);}};\n"
            + "s.exportKey=function(format,k){try{if(!k||!k.extractable)"
            + "throw new Error('key is not extractable');var d=keyData.get(k),r;"
            + "if(k.algorithm.name==='ECDH'){if(format==='raw'){if(d.d)"
            + "throw new Error('cannot export private key as raw');"
            + "r=new Uint8Array(1+dec(d.x).length+dec(d.y).length);r[0]=4;"
            + "r.set(dec(d.x),1);r.set(dec(d.y),1+dec(d.x).length);return Promise.resolve(buf(r));}"
            + "if(format==='jwk'){var jwk={kty:'EC',crv:d.curve,x:d.x,y:d.y,ext:true,key_ops:k.usages};"
            + "if(d.d)jwk.d=d.d;return Promise.resolve(jwk);}}"
            + "else{if(format==='raw')return Promise.resolve(buf(d.bytes));"
            + "if(format==='jwk')return Promise.resolve({kty:'oct',k:enc(d.bytes),ext:true,key_ops:k.usages});}"
            + "throw new Error('unsupported exportKey format: '+format);"
            + "}catch(x){return reject(x);}};\n"
            + "s.deriveBits=function(a,k,length){try{var r,n=name(a),d=keyData.get(k);"
            + "if(length!==null&&length!==undefined&&(length<0||length%8!==0))"
            + "throw new Error('invalid deriveBits output length');"
            + "if(n==='ECDH'){if(k.type!=='private'||!a.public||a.public.type!=='public')"
            + "throw new Error('ECDH requires a private and a public key');"
            + "if(k.usages.indexOf('deriveBits')<0)throw new Error('key usage is not permitted');"
            + "r=dec(b.ecdh(d.curve,d.d,keyData.get(a.public).x,keyData.get(a.public).y));"
            + "if(length!==null&&length!==undefined&&length>r.length*8)"
            + "throw new Error('requested ECDH output is too long');}"
            + "else if(n==='HKDF'){var h=hashName(a),size={"
            + "'SHA-1':20,'SHA-256':32,'SHA-384':48,'SHA-512':64}[h];"
            + "if(k.algorithm.name!=='HKDF'||k.usages.indexOf('deriveBits')<0)"
            + "throw new Error('HKDF key usage is not permitted');"
            + "if(!size)throw new Error('unsupported HKDF hash: '+h);"
            + "if(length===null||length===undefined||length<0||length%8!==0||length>255*size*8)"
            + "throw new Error('invalid HKDF output length');"
            + "var salt=bytes(a.salt),info=bytes(a.info),prk=dec(b.hmac(h,"
            + "enc(salt.length?salt:new Uint8Array(size)),enc(d.bytes))),t=new Uint8Array(0),out=new Uint8Array(0),i=1;"
            + "while(out.length<length/8){t=dec(b.hmac(h,enc(prk),enc((function(){"
            + "var v=new Uint8Array(t.length+info.length+1);v.set(t);v.set(info,t.length);"
            + "v[v.length-1]=i++;return v;})())));"
            + "var next=new Uint8Array(out.length+t.length);next.set(out);next.set(t,out.length);out=next;}"
            + "r=out.subarray(0,length/8);}"
            + "else throw new Error('unsupported deriveBits algorithm: '+n);"
            + "if(length!==null&&length!==undefined)r=r.subarray(0,length/8);"
            + "return Promise.resolve(buf(r));"
            + "}catch(x){return reject(x);}};\n"
            + "s.sign=function(a,k,data){try{if(name(a)!=='HMAC'||k.algorithm.name!=='HMAC')"
            + "throw new Error('only HMAC signing is supported');"
            + "if(k.usages.indexOf('sign')<0)throw new Error('key does not allow signing');"
            + "return Promise.resolve(buf(dec(b.hmac(hashName(k.algorithm),enc(keyData.get(k).bytes),enc(data)))));"
            + "}catch(x){return reject(x);}};\n"
            + "function crypt(encrypt,a,k,data){try{if(k.algorithm.name!=='AES-GCM')"
            + "throw new Error('AES-GCM key required');"
            + "if(k.usages.indexOf(encrypt?'encrypt':'decrypt')<0)"
            + "throw new Error('key usage is not permitted');"
            + "var tag=a.tagLength===undefined?128:a.tagLength;"
            + "return Promise.resolve(buf(dec(b.gcm(encrypt,enc(keyData.get(k).bytes),enc(a.iv),"
            + "enc(a.additionalData||new Uint8Array(0)),enc(data),tag))));"
            + "}catch(x){return reject(x);}}\n"
            + "s.encrypt=function(a,k,data){return crypt(true,a,k,data);};"
            + "s.decrypt=function(a,k,data){return crypt(false,a,k,data);};\n"
            + "Object.defineProperty(c,'subtle',{value:s,configurable:true});\n"
            + "delete window.satusehatCrypto;\n"
            + "})();";

    private SatuSehatWebCrypto() {
    }

    @SuppressWarnings("removal")
    public static void install(WebEngine engine) throws Exception {
        String location = engine.getLocation();
        if (!isTrustedLocation(location)) {
            throw new SecurityException("WebCrypto bridge tidak dipasang pada host SATUSEHAT yang diizinkan.");
        }
        Object nativeSubtle = engine.executeScript("Boolean(window.crypto && window.crypto.subtle)");
        if (Boolean.TRUE.equals(nativeSubtle)) {
            return;
        }
        JSObject window = (JSObject) engine.executeScript("window");
        Bridge bridge = new Bridge(engine);
        window.setMember(BRIDGE_NAME, bridge);
        try {
            engine.executeScript(SHIM);
        } catch (Exception e) {
            window.removeMember(BRIDGE_NAME);
            throw e;
        }
        Object installed = engine.executeScript("Boolean(window.crypto && window.crypto.subtle)");
        if (!Boolean.TRUE.equals(installed)) {
            throw new IllegalStateException("Shim WebCrypto tidak berhasil diaktifkan.");
        }
    }

    private static boolean isTrustedLocation(String value) {
        try {
            URI uri = new URI(value);
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && ("satusehat.kemkes.go.id".equals(host)
                    || "satusehat-stg.dto.kemkes.go.id".equals(host))
                    && uri.getUserInfo() == null && uri.getPort() == -1;
        } catch (Exception e) {
            return false;
        }
    }

    public static final class Bridge {
        private final WebEngine engine;

        private Bridge(WebEngine engine) {
            this.engine = engine;
        }

        public String digest(String algorithm, String data) throws Exception {
            requireTrustedPage();
            return encode(MessageDigest.getInstance(allowedDigest(algorithm)).digest(decode(data)));
        }

        public String generateEc(String curve) throws Exception {
            requireTrustedPage();
            ECParameterSpec parameters = curveParameters(curve);
            KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
            generator.initialize(parameters);
            KeyPair pair = generator.generateKeyPair();
            int size = (parameters.getOrder().bitLength() + 7) / 8;
            ECPrivateKey privateKey = (ECPrivateKey) pair.getPrivate();
            ECPublicKey publicKey = (ECPublicKey) pair.getPublic();
            return encode(fixed(privateKey.getS(), size)) + "."
                    + encode(fixed(publicKey.getW().getAffineX(), size)) + "."
                    + encode(fixed(publicKey.getW().getAffineY(), size));
        }

        public String ecdh(String curve, String privateValue, String x, String y) throws Exception {
            requireTrustedPage();
            ECParameterSpec parameters = curveParameters(curve);
            KeyFactory factory = KeyFactory.getInstance("EC");
            KeyAgreement agreement = KeyAgreement.getInstance("ECDH");
            agreement.init(factory.generatePrivate(
                    new ECPrivateKeySpec(new java.math.BigInteger(1, decode(privateValue)), parameters)));
            agreement.doPhase(factory.generatePublic(new ECPublicKeySpec(
                    new ECPoint(new java.math.BigInteger(1, decode(x)),
                            new java.math.BigInteger(1, decode(y))), parameters)), true);
            return encode(agreement.generateSecret());
        }

        public String hmac(String hash, String key, String data) throws Exception {
            requireTrustedPage();
            Mac mac = Mac.getInstance("Hmac" + allowedDigest(hash).replace("-", ""));
            byte[] keyBytes = decode(key);
            mac.init(new SecretKeySpec(keyBytes.length == 0 ? new byte[1] : keyBytes, mac.getAlgorithm()));
            return encode(mac.doFinal(decode(data)));
        }

        public String gcm(boolean encrypt, String key, String iv, String additionalData,
                String data, int tagLength) throws Exception {
            requireTrustedPage();
            byte[] keyBytes = decode(key);
            byte[] ivBytes = decode(iv);
            byte[] aadBytes = decode(additionalData);
            byte[] input = decode(data);
            if (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32) {
                throw new IllegalArgumentException("Invalid AES-GCM key length.");
            }
            if (ivBytes.length == 0 || ivBytes.length > 1048576) {
                throw new IllegalArgumentException("Invalid AES-GCM IV length.");
            }
            if (tagLength < 96 || tagLength > 128 || tagLength % 8 != 0) {
                throw new IllegalArgumentException("Invalid AES-GCM tag length.");
            }
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(encrypt ? Cipher.ENCRYPT_MODE : Cipher.DECRYPT_MODE,
                    new SecretKeySpec(keyBytes, "AES"), new GCMParameterSpec(tagLength, ivBytes));
            if (aadBytes.length > 0) {
                cipher.updateAAD(aadBytes);
            }
            return encode(cipher.doFinal(input));
        }

        private void requireTrustedPage() throws SecurityException {
            if (!isTrustedLocation(engine.getLocation())) {
                throw new SecurityException("Operasi kriptografi hanya tersedia untuk halaman SATUSEHAT resmi.");
            }
        }

        private static String allowedDigest(String algorithm) {
            if ("SHA-1".equalsIgnoreCase(algorithm)) {
                return "SHA-1";
            }
            if ("SHA-256".equalsIgnoreCase(algorithm)) {
                return "SHA-256";
            }
            if ("SHA-384".equalsIgnoreCase(algorithm)) {
                return "SHA-384";
            }
            if ("SHA-512".equalsIgnoreCase(algorithm)) {
                return "SHA-512";
            }
            throw new IllegalArgumentException("Unsupported digest algorithm.");
        }

        private static ECParameterSpec curveParameters(String curve) throws Exception {
            String name;
            if ("P-256".equals(curve)) {
                name = "secp256r1";
            } else if ("P-384".equals(curve)) {
                name = "secp384r1";
            } else {
                throw new IllegalArgumentException("Unsupported ECDH curve.");
            }
            AlgorithmParameters parameters = AlgorithmParameters.getInstance("EC");
            parameters.init(new ECGenParameterSpec(name));
            return parameters.getParameterSpec(ECParameterSpec.class);
        }

        private static byte[] fixed(java.math.BigInteger value, int size) {
            byte[] source = value.toByteArray();
            byte[] result = new byte[size];
            int sourceOffset = Math.max(0, source.length - size);
            int copyLength = Math.min(source.length, size);
            System.arraycopy(source, sourceOffset, result, size - copyLength, copyLength);
            return result;
        }

        private static byte[] decode(String value) {
            if (value == null || value.length() > 5_592_408) {
                throw new IllegalArgumentException("Invalid or oversized cryptographic input.");
            }
            return Base64.getUrlDecoder().decode(value);
        }

        private static String encode(byte[] value) {
            return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
        }
    }
}

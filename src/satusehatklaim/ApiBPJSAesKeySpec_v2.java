/*
 * Modul dikembangkan Oleh m.Nurkholis
 */

/*
 Kontribusi dari Mas Dhiaz Shahab Dari RS Islam Bontang
*/

package satusehatklaim;

import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class ApiBPJSAesKeySpec_v2 {
    private SecretKeySpec key;
    private IvParameterSpec iv;
    
    public SecretKeySpec getKey() {
        return key;
    }
    
    public void setKey(SecretKeySpec key) {
        this.key = key;
    }
    
    public IvParameterSpec getIv() {
        return iv;
    }
    
    public void setIv(IvParameterSpec iv) {
        this.iv = iv;
    }
}

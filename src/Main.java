import java.io.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.Base64;

class Note implements Serializable{
    private static final long serialVersionUID = 1l;

    private String title;
    private transient String content;
    private transient String password;

    public Note(String title, String content,String password ){
        this.title=title;
        this.content=content;
        this.password=password;
    }

    private void writeObject(ObjectOutputStream out) throws IOException{
        try{
            out.defaultWriteObject();
            String encrypted = encrypt(content,password);
            out.writeObject(encrypted);
        }catch (Exception e){
            throw new IOException("Failed:",e);
        }
    }
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        try{
            String encrypted=(String) in.readObject();
            content=encrypted;
        }catch (Exception e){
            throw new IOException("Read encrypted data failed:", e);
        }
    }
    public void setPassword(String password) throws Exception{
        this.content=decrypt(this.content,password);
        this.password=password;
    }
    @Override
    public String toString(){
        return title +" "+ content;
    }
//    ==AES Encryption helpers==
    private String encrypt(String data, String password) throws Exception{
        Cipher cipher = Cipher.getInstance("AES");
        SecretKeySpec secretKey = getKeyFromPassword(password);
        cipher.init(Cipher.ENCRYPT_MODE,secretKey);
        return Base64.getEncoder().encodeToString(cipher.doFinal(data.getBytes()));
    }

    private String decrypt(String encryptedData,String password) throws Exception{
        Cipher cipher = Cipher.getInstance("AES");
        SecretKeySpec secretKey = getKeyFromPassword(password);
        cipher.init(Cipher.DECRYPT_MODE,secretKey);
        return new String(cipher.doFinal(Base64.getDecoder().decode(encryptedData)));
    }

    private SecretKeySpec getKeyFromPassword(String password) throws Exception{
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] key = sha.digest(password.getBytes("UTF-8"));
        return new SecretKeySpec(Arrays.copyOf(key,16),"AES");
    }
}

public class Main {
    public static void main(String[] args) {

    }
}
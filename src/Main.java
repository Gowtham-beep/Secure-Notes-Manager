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
    List<Note> notes = new ArrayList<>();
    Scanner sc = new Scanner(System.in);
    String password = null;
while (true){
    System.out.println("\n1. Set/Change Password  2. Add Note  3. View Notes  4. Save  5. Load  6. Exit");
    int choice = sc.nextInt();
    sc.nextLine();

    switch (choice){
        case 1:
            System.out.print("Enter password: ");
            password = sc.nextLine();
            System.out.println("Password set!");
            break;
        case 2:
            if (password == null) {
                System.out.println("Set password first!");
                break;
            }else{
                System.out.print("Title: ");
                String title = sc.nextLine();
                System.out.print("Content: ");
                String content = sc.nextLine();
                notes.add(new Note(title, content, password));
            }

            break;
        case 3:
            if(notes.isEmpty()){
                System.out.println("No notes yet");
            }else{
                notes.forEach(System.out::println);
            }
            break;
        case 4:
            if (password == null) {
                System.out.println("Set password first!");
                break;
            }
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("notes.ser"))) {
                out.writeObject(notes);
                System.out.println("Notes saved securely!");
            } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            break;
        case 5:
            System.out.print("Enter password to decrypt: ");
            String loadPassword = sc.nextLine();
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("notes.ser"))) {
                notes = (List<Note>) in.readObject();
                // Set password and decrypt each note
                for (Note n : notes) {
                    n.setPassword(loadPassword);
                }
                System.out.println("Notes loaded successfully!");
            } catch (Exception e) {
                System.out.println("Failed to load notes. Wrong password or corrupt file.");
                notes.clear();
            }
            break;
        case 6:
            System.out.println("Goodbye!");
            System.exit(0);
            break;
    }
}

    }
}
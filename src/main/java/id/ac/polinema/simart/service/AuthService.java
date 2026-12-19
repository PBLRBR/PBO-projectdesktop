package id.ac.polinema.simart.service;

import id.ac.polinema.simart.config.DatabaseConnection;
import id.ac.polinema.simart.model.Admin;
import java.sql.*;
import java.util.*;
import java.security.MessageDigest;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class AuthService {
    private final DatabaseConnection db;
    private Admin current;
    public AuthService(){this(null);}
    public AuthService(DatabaseConnection db){this.db=db;}
    public Admin login(String user,char[] password) {
        try {
            current=null;
            String name=user==null?"":user.trim();
            Admin found;
            if(db==null) {
                found="admin".equals(name)&&Arrays.equals(password,"admin123".toCharArray())?new Admin("Administrator","admin"):null;
            } else {
                found=db.read(c->{
                    try(PreparedStatement p=c.prepareStatement("SELECT nama,username,password_hash FROM public.users WHERE username=? AND active=true AND role='admin'")) {
                        p.setString(1,name);
                        try(ResultSet r=p.executeQuery()) {
                            if(r.next()&&verifyPassword(password,r.getString("password_hash")))return new Admin(r.getString("nama"),r.getString("username"));
                            return null;
                        }
                    }
                });
            }
            if(found==null)throw new IllegalArgumentException("Username atau password salah.");
            current=found;return found;
        } finally { Arrays.fill(password,'\0'); }
    }
    public static boolean verifyPassword(char[] password,String encoded) {
        try {
            String[] parts=encoded.split("\\$",-1);
            if(parts.length!=4||!"pbkdf2".equals(parts[0]))return false;
            int iterations=Integer.parseInt(parts[1]);
            if(iterations<600000||iterations>2000000)return false;
            byte[] salt=Base64.getDecoder().decode(parts[2]),expected=Base64.getDecoder().decode(parts[3]);
            if(salt.length<16||expected.length!=32)return false;
            PBEKeySpec spec=new PBEKeySpec(password,salt,iterations,256);
            try { return MessageDigest.isEqual(expected,SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded()); }
            finally { spec.clearPassword(); }
        }catch(Exception e){return false;}
    }
    public String requireUsername(){if(current==null)throw new IllegalArgumentException("Silakan login admin terlebih dahulu.");return current.username();}
    public void logout(){current=null;}
}

package main.java.com.config;

public interface PasswordEncoder {

    String encode(String rawPassword);

    boolean matches(String rawPassword, String storedHash);
}

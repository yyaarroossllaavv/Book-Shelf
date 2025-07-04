package com.project.bookshelf.service;

import com.project.bookshelf.dto.LoginRequest;
import com.project.bookshelf.dto.LoginResponse;
import com.project.bookshelf.dto.RegisterRequest;
import com.project.bookshelf.entity.User;
import com.project.bookshelf.repository.UserRepository;
import com.project.bookshelf.util.JwtUtil;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${recaptcha.secret}")
    private String recaptchaSecret;

    @Value("${app.base-url}")
    private String baseUrl;

    public void register(RegisterRequest request) throws Exception {
        // Validate reCAPTCHA
//        String recaptchaUrl = "https://www.google.com/recaptcha/api/siteverify?secret=" + recaptchaSecret + "&response=" + request.getRecaptchaToken();
//        String recaptchaResponse = restTemplate.getForObject(recaptchaUrl, String.class);
//        if (!recaptchaResponse.contains("\"success\": true")) {
//            throw new Exception("Invalid reCAPTCHA");
//        }

        // Validate input
        if (request.getUsername() == null || request.getUsername().isEmpty()) {
            throw new Exception("Username is required");
        }
        if (request.getEmail() == null || !request.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new Exception("Invalid email");
        }
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            throw new Exception("Password must be at least 6 characters");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new Exception("Email already exists");
        }
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new Exception("Username already exists");
        }

        // Create user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        //      user.setVerified(false); для проверки аутентификации false меняется на true
        user.setVerified(true);
        user.setVerificationToken(UUID.randomUUID().toString());
        user.setTokenExpiry(LocalDateTime.now().plusHours(24));

        userRepository.save(user);

        // Send verification email
//        sendVerificationEmail(user);
    }

//    private void sendVerificationEmail(User user) throws MessagingException {
//        MimeMessage message = mailSender.createMimeMessage();
//        MimeMessageHelper helper = new MimeMessageHelper(message, true);
//        helper.setTo(user.getEmail());
//        helper.setSubject("Verify Your Email");
//        String verificationLink = baseUrl + "/api/users/verify?token=" + user.getVerificationToken();
//        helper.setText("Please verify your email by clicking the following link: <a href=\"" + verificationLink + "\">Verify Email</a>", true);
//        mailSender.send(message);
//    }

    public void verifyEmail(String token) throws Exception {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new Exception("Invalid verification token"));
        if (user.getTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new Exception("Verification token expired");
        }
        user.setVerified(true);
        user.setVerificationToken(null);
        user.setTokenExpiry(null);
        userRepository.save(user);
    }

    public LoginResponse login(LoginRequest request) throws Exception {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new Exception("Invalid credentials"));
        if (!user.isVerified()) {
            throw new Exception("Account not verified");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new Exception("Invalid credentials");
        }
        String token = jwtUtil.generateToken(user.getUsername());
        return new LoginResponse(token);
    }
}
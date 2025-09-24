package com.controller;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.dao.PasswordTokenDao;
import com.dao.RegistrationDao;
import com.entity.PasswordResetToken;
import com.entity.Registration;
import com.entity.Users;
import com.service.ImageService;
import com.service.LoginService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;

@Controller
public class LoginController {

    private final ImageService imageService;

	@Autowired
    private RegistrationDao registrationdao;

    @Autowired
    LoginService sc;
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private PasswordTokenDao tokenDao;

    LoginController(ImageService imageService) {
        this.imageService = imageService;
    }

    @RequestMapping("/")
    public String home() {
        return "index"; 
    }
    

    @RequestMapping("/signup")
    public String signupnavigation() {
        return "registration";
    }

    @RequestMapping("/loginpage")
    public ModelAndView loginnavigation() {
        ModelAndView mv = new ModelAndView("login");
        mv.addObject("user", new Users());  
        return mv;
    }

    @RequestMapping("/forgot-password")
    public String showForgotPasswordForm(Model model) {
        model.addAttribute("status", "");
        return "forgot_password"; // maps to templates/forgot_password.html
    }
    @RequestMapping("/successful")
    public String showSuccessPage() {
        return "successful";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("registration", new Registration());
        return "registration";
    }

    // Handles registration form submission
   @RequestMapping(value = "/userregister", method = RequestMethod.POST)
   public String submitregistration(@ModelAttribute Registration rgs, Model model) {
       sc.addregisterdata(rgs); 

       model.addAttribute("status", "Registration successful! Please login.");
       return "registration_successful";  
   }

   @GetMapping("/logout")
   public String logout(HttpSession session) {
       session.invalidate(); 
       return "redirect:/";  
   }

// Handles login form submission and checks details with Registration data
   @RequestMapping(value = "/userlogin", method = RequestMethod.POST)
   public ModelAndView loginUser(HttpServletRequest request, @ModelAttribute("user") Users user) {
       String email = user.getEmail();
       String mobileno = user.getMobileno();
       String password = user.getPassword();

       ModelAndView mv = new ModelAndView();

       // First check if user exists by email
       Registration registration = registrationdao.findByEmail(email);
       
       if (registration == null && mobileno != null && !mobileno.isEmpty()) {
           // If not found by email, try by mobile number
           registration = registrationdao.findByMobileno(mobileno);
       }

       if (registration != null) {
           // User exists, now verify password
           if (registration.getPassword().equals(password)) {
               // Password matches - successful login
               sc.addCorrectUsersData(registration);
               HttpSession session = request.getSession();
               session.setAttribute("active-user", registration);
               session.setAttribute("user-login", "registration");
               mv.setViewName("index");
           } else {
               // Password doesn't match
               mv.addObject("user", user);
               mv.addObject("status", "Incorrect password. Please try again.");
               mv.setViewName("login");
           }
       } else {
           // User not found
           mv.addObject("user", new Users());
           mv.addObject("status", "User not registered! Please create an account.");
           mv.setViewName("login");
       }

       return mv;
   }
    
//    method for OTP
    public String generateOTP() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        String otpString = String.valueOf(otp);
        System.out.println("Generated OTP: " + otpString); // Add this line
        return otpString;
    }
    
//    Method to send OTP mail for reset LInk
    @RequestMapping(value = "/send-reset-link", method = RequestMethod.POST)
    public ModelAndView processForgotPassword(@RequestParam("email") String email, HttpServletRequest request) {
        ModelAndView mv = new ModelAndView("forgot_password");
        Registration registn = registrationdao.findByEmail(email);

        if (registn != null) {
            try {
                //this will Clear previous token
                tokenDao.deleteByEmail(email);
                
                //this will generate 6 digit OTP on email
                String otp = generateOTP();
                LocalDateTime ldt = LocalDateTime.now();


                // this will Generate token on email

                PasswordResetToken resetToken = new PasswordResetToken();
                resetToken.setEmail(email);
                resetToken.setToken(otp.trim()); // get saved in database
                resetToken.setLdt(LocalDateTime.now());
                tokenDao.save(resetToken);
                System.out.println("Stored token: " + otp);

                // this is the Reset link
                String resetLink = request.getScheme() + "://" + request.getServerName() +
                        (request.getServerPort() != 80 ? ":" + request.getServerPort() : "") +
                        "/reset-password-form?";

                // this will Send Email
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom("nk7270053@gmail.com");
                message.setTo(email);
                message.setSubject("Password Reset OTP");
                message.setText("Hi " + registn.getFirstname() + ",\n\n" +
                        "Your OTP for password reset is: " + otp + 
                        "\n\nNote: This OTP will expire in 5 minutes.");
                System.out.println("Sending OTP: " + otp); 
                mailSender.send(message);
                mv.setViewName("verify_otp");
                return mv;
            } catch (Exception e) {
                e.printStackTrace();
                mv.addObject("status", "Error sending OTP.");
            }
        } else {
            mv.addObject("status", "No account found with this email.");
        }
        return mv;
    }
    
//    Method to map verify-OTP page and also redirect to reset Password page after successful Validation
    @GetMapping("/verify-otp")
    public String showVerifyOtpForm(@RequestParam("email") String email, Model model) {
        model.addAttribute("email", email);
        return "verify_otp";
    }
    
    @RequestMapping(value = "/verify-otp", method = RequestMethod.POST)
    public String verifyotp(@RequestParam("email") String email, 
                          @RequestParam("token") String token,
                          RedirectAttributes redirectAttributes) {
        System.out.println("Verifying OTP - Email: " + email + ", Token: " + token);
        
        PasswordResetToken resettoken = tokenDao.findByEmailAndToken(email, token);
        System.out.println("Token from DB: " + (resettoken != null ? resettoken.getToken() : "null"));
        
        if (resettoken == null) {
            System.out.println("Token not found in DB");
            redirectAttributes.addFlashAttribute("status", "Invalid OTP");
            redirectAttributes.addAttribute("email", email);
            return "redirect:/verify-otp";
        }
        
        LocalDateTime tokentime = resettoken.getLdt();
        System.out.println("Token time: " + tokentime);
        System.out.println("Current time: " + LocalDateTime.now());
        
        if (tokentime.plusMinutes(5).isBefore(LocalDateTime.now())) {
            System.out.println("Token expired");
            redirectAttributes.addFlashAttribute("status", "OTP has expired. Generate a new one");
            redirectAttributes.addAttribute("email", email);
            return "redirect:/verify-otp";
        }
        
        System.out.println("OTP verification successful");
        redirectAttributes.addAttribute("email", email);
        return "redirect:/reset-password-form";
    }

    @GetMapping("/reset-password-form")
    public String showResetForm(@RequestParam("email") String email, Model model) {
        model.addAttribute("email", email);
        return "reset_password";
    }
    
//    Reset Process with Deletion of token after completion
    
    @Transactional
    @RequestMapping("/reset-password")
    public ModelAndView processResetPassword(@RequestParam("email") String email,
                                           @RequestParam("newPassword") String newPassword,
                                           @RequestParam("confirmPassword") String confirmPassword) {
        ModelAndView mv = new ModelAndView();

        if (!newPassword.equals(confirmPassword)) {
            mv.addObject("status", "Passwords do not match.");
            mv.setViewName("reset_password");
            return mv;
        }

        try {
            Registration reg = registrationdao.findByEmail(email);
            if (reg != null) {
                reg.setPassword(newPassword);
                registrationdao.save(reg);
                tokenDao.deleteByEmail(email); // Now works with transaction
                mv.setViewName("redirect:/loginpage");
            } else {
                mv.addObject("status", "User not found.");
                mv.setViewName("reset_password");
            }
        } catch (Exception e) {
            mv.addObject("status", "An error occurred during password reset. Please try again.");
            mv.setViewName("reset_password");
        }

        return mv;
    }
        
}
package net.ossama.smartplatformeteacher.controller;


import net.ossama.smartplatformeteacher.Model.Publication;
import net.ossama.smartplatformeteacher.Model.User;
import net.ossama.smartplatformeteacher.payload.response.JwtResponse;
import net.ossama.smartplatformeteacher.payload.request.LoginRequest;
import net.ossama.smartplatformeteacher.payload.response.LoginResponse;
import net.ossama.smartplatformeteacher.payload.response.MessageResponse;
import net.ossama.smartplatformeteacher.payload.request.SignupRequest;
import net.ossama.smartplatformeteacher.security.jwt.JwtUtils;
import net.ossama.smartplatformeteacher.service.PublicationService;
import net.ossama.smartplatformeteacher.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserService userService;
    @Autowired
    private PublicationService publicationService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);


        System.out.println("Is user authenticated? " + authentication.isAuthenticated());

        String jwt = jwtUtils.generateJwtToken(authentication);

        // Récupérer l'utilisateur depuis l'email (ou ID)
        User user = userService.findByEmail(loginRequest.getEmail());
        System.out.println("info de login");
        //System.out.println(user.getFullName());
        //System.out.println(jwt);
        //LoginResponse loginResponse=new LoginResponse(jwt,user);
        //System.out.println(loginResponse.getUser());
        //System.out.println(loginResponse.getToken());
       // return ResponseEntity.ok(new JwtResponse(jwt));
        return ResponseEntity.ok(new LoginResponse(jwt,user));

    }


    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
      /*  if (userService.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already taken!"));
        }*/
        User user = new User();
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(signUpRequest.getPassword());
        user.setFullName(signUpRequest.getFullName());
        userService.createUser(user);
        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }


}
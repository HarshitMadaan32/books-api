package com.harshit.database.services.impl;

import com.harshit.database.domain.Role;
import com.harshit.database.domain.dto.UserDto;
import com.harshit.database.domain.entities.UserEntity;
import com.harshit.database.mappers.Mapper;
import com.harshit.database.repositories.UserRepository;
import com.harshit.database.security.JwtService;
import com.harshit.database.services.CustomUserDetailsService;
import com.harshit.database.services.UserService;
import jakarta.persistence.EntityExistsException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;

    private Mapper<UserEntity,UserDto> userMapper;

    @Autowired
    private AuthenticationManager authManager;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private JwtService jwtService;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, Mapper<UserEntity,UserDto> userMapper ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    public UserDto registerUser(UserDto userDto){
        if(userRepository.findByUsername(userDto.getUsername()).isPresent()){
            throw new EntityExistsException("user exist. pls login");
        }

        UserEntity userEntity = userMapper.mapFrom(userDto);
        userEntity.setPassword(passwordEncoder.encode(userDto.getPassword()));
        userEntity.setRole(Role.USER);

        UserEntity savedUser = userRepository.save(userEntity);
        return userMapper.mapTo(savedUser);
    }

    public Map<String, Object> login(UserDto userDto) {
        Authentication authentication = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(userDto.getUsername(), userDto.getPassword())
        );
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        return Map.of(
                "token", token,
                "username", userDetails.getUsername(),
                "roles", roles
        );
    }
}

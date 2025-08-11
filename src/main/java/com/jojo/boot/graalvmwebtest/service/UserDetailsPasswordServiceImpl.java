package com.jojo.boot.graalvmwebtest.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.stereotype.Service;

//@Service
//public class UserDetailsPasswordServiceImpl implements UserDetailsPasswordService {
//
//    private final UserRepo userRepo;
//
//    @Override
//    public UserDetails updatePassword(UserDetails user, String newPassword) {
//        return userRepo.findOptionalByUsername(user.getUsername())
//                .map(userFromDb -> userRepo.save(userFromDb.withPassword(newPassword)))
//                .orElseThrow();
//    }
//}

//package com.siddu.agent.security;
//
//
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//@Component
//public class GitHubJwtTestRunner implements CommandLineRunner {
//
//    private final GitHubAppJwtService jwtService;
//
//    public GitHubJwtTestRunner(GitHubAppJwtService jwtService) {
//        this.jwtService = jwtService;
//    }
//
//    @Override
//    public void run(String... args) {
//
//        String token = jwtService.generateAppJwt();
//
//        System.out.println("GitHub App JWT generated successfully!");
//
//        String[] parts = token.split("\\.");
//
//        System.out.println("JWT segments: " + parts.length);
//        System.out.println("JWT length: " + token.length());
//    }
//}
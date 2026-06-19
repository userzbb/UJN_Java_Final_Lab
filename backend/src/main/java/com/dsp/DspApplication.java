package com.dsp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DspApplication {
    public static void main(String[] args) {
        SpringApplication.run(DspApplication.class, args);
        System.out.println("=== DSP Teaching Backend started on port 8088 ===");
    }
}

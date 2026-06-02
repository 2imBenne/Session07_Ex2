package com.session07_bai2.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class SecurityAspect {

    private String currentUserRole = "VIP";

    @Before("execution(* com.session07_bai2.service.ProductService.add*(..))")
    public void verifyUser(JoinPoint joinPoint) {
        if (!"ADMIN".equals(currentUserRole)) {
            throw new RuntimeException("TRUY CAP BI TU CHOI: User khong co quyen thuc hien hanh dong nay.");
        }
    }
}

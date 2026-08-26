package com.homework.config;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLogAnnotation {
    String operationType();
    String operationModule();
    String operationDesc() default "";
}

package com.example.demo.resolver;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * ArgumentResolver가 처리할 커스텀 어노테이션
 * 이 어노테이션이 붙은 파라미터는 RequestInfoArgumentResolver에 의해 주입됨
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface CurrentRequestInfo {
}

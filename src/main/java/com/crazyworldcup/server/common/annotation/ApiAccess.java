package com.crazyworldcup.server.common.annotation;

import com.crazyworldcup.server.common.constant.RoleConstant;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiAccess {

    boolean login() default false;

    int role() default RoleConstant.GUEST;
}

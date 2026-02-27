package dev.ps.shared.basics.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.TYPE_USE;

@Documented
@Retention ( RetentionPolicy.RUNTIME )
@Target ( value = TYPE_USE )
public @interface Nullable {}

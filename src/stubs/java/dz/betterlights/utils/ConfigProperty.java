package dz.betterlights.utils;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/** Compile time stub, see libs/README.md */
@Retention(RetentionPolicy.RUNTIME)
public @interface ConfigProperty
{
    String name() default "";

    String defaultValue() default "";

    float min() default 0;

    float max() default 0;

    EnumPropertyType type() default EnumPropertyType.DEFAULT;

    enum EnumPropertyType
    {
        DEFAULT, COLOR_PICKER
    }
}

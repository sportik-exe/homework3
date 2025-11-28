package gigabank.accountmanagement.annotations.logging;

import gigabank.accountmanagement.annotations.LogExecutionTime;

import java.lang.reflect.Method;
import java.util.Arrays;

public class PerformanceLogger {
    public static Object invoke(Object target, String methodName, Object... args) {
        try {
            Class<?> clazz = target.getClass();

            Class<?>[] paramTypes = Arrays.stream(args)
                    .map(Object::getClass)
                    .toArray(Class<?>[]::new);

            Method method = clazz.getMethod(methodName, paramTypes);

            if (method.isAnnotationPresent(LogExecutionTime.class)) {
                String name = method.getName();
                long start = System.currentTimeMillis();
                System.out.println(name + " started");

                Object result = method.invoke(target, args);

                long end = System.currentTimeMillis();
                System.out.println(name + " finished, duration: " + (end - start) + " ms");

                return result;
            }

            return method.invoke(target, args);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

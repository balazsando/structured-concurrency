package com.balazsando.scopedvalue;

import java.util.concurrent.Callable;
import java.util.concurrent.StructuredTaskScope;

public class A_UsingScopedValues {
    static void main() throws InterruptedException {
        ScopedValue<String> scopedValue = ScopedValue.newInstance();

        Callable<String> task = () -> {
            if (scopedValue.isBound()) {
                String value = scopedValue.get();
                System.out.println("Scoped value bound to " + value);
                return value;
            } else {
                System.out.println("Scoped value not bound");
                return "Unbound";
            }
        };

        ScopedValue.where(scopedValue, "KEY").run(() -> {
            try (var scope = new StructuredTaskScope<String>()) {
                scope.fork(task);
                scope.join();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }
}

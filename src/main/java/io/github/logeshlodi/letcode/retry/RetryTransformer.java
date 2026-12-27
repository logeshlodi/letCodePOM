package io.github.logeshlodi.letcode.retry;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

/**
 * Gives every test the {@link RetryAnalyzer} without writing
 * {@code @Test(retryAnalyzer = RetryAnalyzer.class)} on each one.
 *
 * <p>An annotation transformer runs while TestNG reads the test classes and can change any
 * {@code @Test} attribute. It is registered once in
 * src/test/resources/META-INF/services/org.testng.ITestNGListener. A test that names its own
 * analyzer keeps it.
 */
public class RetryTransformer implements IAnnotationTransformer {

    @Override
    @SuppressWarnings("rawtypes") // TestNG's interface uses raw Class and Constructor types
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        Class<?> current = annotation.getRetryAnalyzerClass();
        // TestNG's "no analyzer" placeholder is an internal class, so compare by name rather than import it.
        if (current == null || current.getSimpleName().equals("DisabledRetryAnalyzer")) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }
}

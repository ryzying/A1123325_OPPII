import java.lang.reflect.*;

// Reflection example: inspect the game manager and call getInstance dynamically.
public class ReflectionDemo {
    public static void main(String[] args) throws Exception {
        Class<?> type = Class.forName("GameManager");
        Method method = type.getDeclaredMethod("getInstance");
        method.setAccessible(true);
        Object instance = method.invoke(null);
        System.out.println("Reflection successfully invoked Singleton: " + instance.getClass().getName());
        for (Method m : type.getDeclaredMethods())
            System.out.println("Method: " + m.getName());
    }
}

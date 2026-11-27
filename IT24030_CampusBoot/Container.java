import java.lang.reflect.Field;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

// A tiny IoC container: creates @Component beans and injects @Value fields.
public class Container {

    // LinkedHashMap keeps registration order, so output is predictable.
    private final Map<String, Object> beans = new LinkedHashMap<>();

    public void scan(Class<?>... classes) {
        for (Class<?> clazz : classes) {
            Component component = clazz.getAnnotation(Component.class);
            if (component == null) {
                System.out.println("[Container] Skipped: " + clazz.getSimpleName() + " (no @Component)");
                continue;
            }
            String name = component.value().isEmpty() ? defaultName(clazz) : component.value();
            try {
                Object instance = clazz.getDeclaredConstructor().newInstance();
                beans.put(name, instance);
                System.out.println("[Container] Registered: " + name + " (" + clazz.getSimpleName() + ")");
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Cannot create bean " + clazz.getName(), e);
            }
        }
    }

    public void injectValues(Map<String, String> config) {
        for (Object bean : beans.values()) {
            Class<?> clazz = bean.getClass();
            for (Field field : clazz.getDeclaredFields()) {
                Value value = field.getAnnotation(Value.class);
                if (value == null) continue;

                String key = value.value();
                String raw = config.get(key);
                if (raw == null) continue; // key missing in config: leave field unchanged

                try {
                    field.setAccessible(true);
                    if (field.getType() == int.class || field.getType() == Integer.class) {
                        field.set(bean, Integer.parseInt(raw.trim()));
                    } else if (field.getType() == String.class) {
                        field.set(bean, raw);
                    } else {
                        continue; // unsupported type
                    }
                    System.out.println("[Container] Injected: " + key + " -> "
                            + clazz.getSimpleName() + "." + field.getName());
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("Cannot inject " + field.getName(), e);
                }
            }
        }
    }

    public Object getBean(String name) {
        return beans.get(name);
    }

    public Collection<Object> getBeans() {
        return beans.values();
    }

    // "GradeController" -> "gradeController"
    private static String defaultName(Class<?> clazz) {
        String simple = clazz.getSimpleName();
        return Character.toLowerCase(simple.charAt(0)) + simple.substring(1);
    }
}

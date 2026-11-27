import java.lang.reflect.Method;

// Finds the bean method whose @Route path matches the request and calls it.
public class Router {

    public static String dispatch(Container c, String path) {
        for (Object bean : c.getBeans()) {
            for (Method method : bean.getClass().getDeclaredMethods()) {
                Route route = method.getAnnotation(Route.class);
                if (route != null && route.path().equals(path)) {
                    try {
                        method.setAccessible(true);
                        return (String) method.invoke(bean);
                    } catch (ReflectiveOperationException e) {
                        throw new RuntimeException("Cannot invoke " + method.getName(), e);
                    }
                }
            }
        }
        return "404 Not Found: " + path;
    }
}

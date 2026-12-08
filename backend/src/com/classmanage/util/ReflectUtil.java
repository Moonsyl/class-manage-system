package com.classmanage.util;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 【考核要点1：反射机制】
 * 通过反射实现"将字符串作为函数名调用"的功能。
 *
 * 两个应用场景：
 * 1. ReflectUtil.invoke(className, methodName, args)  —— 按类名字符串 + 方法名字符串，动态创建对象并调用方法；
 * 2. BaseServlet.dispatch(...) —— Servlet 收到请求中的 method=xxx 参数后，
 *    用 getMethod(方法名字符串, 参数类型) 找到对应方法并 invoke 执行，实现一个 Servlet 分发多个业务方法。
 */
public class ReflectUtil {

    /**
     * 根据类名字符串 + 方法名字符串，反射创建实例并调用方法。
     *
     * @param className  类全名字符串，如 "com.classmanage.service.StatsService"
     * @param methodName 方法名字符串，如 "countActivity"
     * @param args       方法参数（按实际类型匹配重载）
     * @return 方法返回值
     */
    public static Object invoke(String className, String methodName, Object... args) throws Exception {
        // 1. 根据字符串加载类
        Class<?> clazz = Class.forName(className);
        // 2. 根据参数类型找到对应的方法（字符串作为函数名的核心）
        Class<?>[] types = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) {
            types[i] = args[i].getClass();
        }
        Method method = clazz.getMethod(methodName, types);
        // 3. 反射创建实例并调用
        Constructor<?> ctor = clazz.getDeclaredConstructor();
        ctor.setAccessible(true);
        Object instance = ctor.newInstance();
        return method.invoke(instance, args);
    }

    /**
     * 静态方法的反射调用（不需要创建实例）
     */
    public static Object invokeStatic(String className, String methodName, Object... args) throws Exception {
        Class<?> clazz = Class.forName(className);
        Class<?>[] types = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) {
            types[i] = args[i].getClass();
        }
        Method method = clazz.getMethod(methodName, types);
        return method.invoke(null, args);
    }

    /**
     * 打印某个类的全部 public 方法名（测试页可用于展示反射结果）
     */
    public static String listMethods(String className) throws Exception {
        Class<?> clazz = Class.forName(className);
        StringBuilder sb = new StringBuilder();
        Arrays.stream(clazz.getMethods())
              .map(Method::getName)
              .distinct()
              .forEach(n -> sb.append(n).append("\n"));
        return sb.toString();
    }
}

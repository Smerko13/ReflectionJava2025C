package reflection.api;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Set;

public class InvestigatorImp  implements Investigator {
    Object obj;
    Class clazz;

    @Override
    public void load(Object anInstanceOfSomething) {
        this.obj = anInstanceOfSomething;
        this.clazz = anInstanceOfSomething.getClass();
    }

    @Override
    public int getTotalNumberOfMethods() {
        return clazz.getDeclaredMethods().length;
    }

    @Override
    public int getTotalNumberOfConstructors() {
        return clazz.getDeclaredConstructors().length;
    }

    @Override
    public int getTotalNumberOfFields() {
        return clazz.getDeclaredFields().length;
    }

    @Override
    public Set<String> getAllImplementedInterfaces() {
        Set<String> interfacesSet = new java.util.HashSet<>();
        Class[] interfaces = clazz.getInterfaces();
        for (Class iface : interfaces) {
            interfacesSet.add(iface.getSimpleName());
        }
        return interfacesSet;
    }

    @Override
    public int getCountOfConstantFields() {
        int count = 0;
        for (java.lang.reflect.Field field : clazz.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isFinal(field.getModifiers())) {
                count++;
            }
        }
        return count;
    }

    @Override
    public int getCountOfStaticMethods() {
        int count = 0;
        for (java.lang.reflect.Method method : clazz.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isStatic(method.getModifiers())) {
                count++;
            }
        }
        return count;
    }

    @Override
    public boolean isExtending() {
        return !clazz.getSuperclass().equals(Object.class);
    }

    @Override
    public String getParentClassSimpleName() {
        Class<?> superclass = clazz.getSuperclass();
        return (superclass != null) ? superclass.getSimpleName() : null;
    }

    @Override
    public boolean isParentClassAbstract() {
        Class<?> superclass = clazz.getSuperclass();
        return (superclass != null) && java.lang.reflect.Modifier.isAbstract(superclass.getModifiers());
    }

    @Override
    public Set<String> getNamesOfAllFieldsIncludingInheritanceChain() {
        Set<String> fieldNames = new java.util.HashSet<>();
        Class<?> currentClass = clazz;

        while (currentClass != null) {
            for (java.lang.reflect.Field field : currentClass.getDeclaredFields()) {
                fieldNames.add(field.getName());
            }
            currentClass = currentClass.getSuperclass();
        }

        return fieldNames;
    }

    @Override
    public int invokeMethodThatReturnsInt(String methodName, Object... args) {
        int returnValue = 0;
        try {
            Method func = this.obj.getClass().getMethod(methodName, new Class[]{});
            returnValue = (int) func.invoke(this.obj, args);
        } catch (Exception e) {
        }
        return returnValue;
    }

    @Override
    public Object createInstance(int numberOfArgs, Object... args) {
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() == numberOfArgs) {
                try {
                    constructor.setAccessible(true);
                    return constructor.newInstance(args);
                } catch (Exception e) {
                    // Handle exception if needed, e.g., log it
                }
            }
        }
        return null;
    }

    @Override
    public Object elevateMethodAndInvoke(String name, Class<?>[] parametersTypes, Object... args) {
        try {
            java.lang.reflect.Method method = clazz.getDeclaredMethod(name, parametersTypes);
            method.setAccessible(true);
            return method.invoke(obj, args);
        } catch (Exception e) {
            return null; // or throw an exception, depending on your error handling strategy
        }
    }

    @Override
    public String getInheritanceChain(String delimiter) {
        StringBuilder inheritanceChain = new StringBuilder();
        Class<?> currentClass = clazz;

        while (currentClass != null) {
            inheritanceChain.insert(0,currentClass.getSimpleName());
            currentClass = currentClass.getSuperclass();
            if (currentClass != null) {
                inheritanceChain.insert(0,delimiter);
            }
        }
        return inheritanceChain.toString();
    }
}
package btw.community.arminias.customdifficulty;

import btw.world.util.difficulty.Difficulties;
import btw.world.util.difficulty.Difficulty;
import net.devtech.grossfabrichacks.GrossFabricHacks;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DifficultyGenerator {
    private static Class<?> customDifficultyClass;

    public static Difficulty generateDifficulty(Map<String, Object> properties) {
        if (customDifficultyClass == null) {
            ClassNode klass = new ClassNode();
            klass.name = "btw/community/arminias/customdifficulty/GeneratedDifficulty";
            klass.superName = Type.getInternalName(Difficulty.class);
            klass.access = Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER;
            klass.version = 61;

            FieldNode fieldNode = new FieldNode(Opcodes.ACC_PUBLIC, "properties", "Ljava/util/Map;", null, null);
            klass.fields.add(fieldNode);
            fieldNode.access = Opcodes.ACC_PUBLIC;

            MethodNode constructorNode = new MethodNode(Opcodes.ACC_PUBLIC, "<init>", "(Ljava/util/Map;)V", null, null);
            klass.methods.add(constructorNode);
            constructorNode.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
            constructorNode.instructions.add(new LdcInsnNode("GeneratedDifficulty"));
            constructorNode.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, "btw/world/util/difficulty/Difficulty", "<init>", "(Ljava/lang/String;)V", false));
            constructorNode.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
            constructorNode.instructions.add(new VarInsnNode(Opcodes.ALOAD, 1));
            constructorNode.instructions.add(new FieldInsnNode(Opcodes.PUTFIELD, "btw/community/arminias/customdifficulty/GeneratedDifficulty", "properties", "Ljava/util/Map;"));
            constructorNode.instructions.add(new InsnNode(Opcodes.RETURN));
            constructorNode.access = Opcodes.ACC_PUBLIC;

            Method[] methods = Difficulty.class.getDeclaredMethods();
            List<MethodNode> methodNodes = klass.methods;
            for (Method method : methods) {
                if (!Modifier.isPublic(method.getModifiers()) || method.getName().contains("getLocalizedName")) {
                    continue;
                }
                MethodNode methodNode = new MethodNode(Opcodes.ACC_PUBLIC, method.getName(), Type.getMethodDescriptor(method), null, null);
                methodNodes.add(methodNode);

                // Get return value from properties
                methodNode.visitCode();
                methodNode.visitVarInsn(Opcodes.ALOAD, 0);
                methodNode.visitFieldInsn(Opcodes.GETFIELD, "btw/community/arminias/customdifficulty/GeneratedDifficulty", "properties", "Ljava/util/Map;");
                methodNode.visitLdcInsn(method.getName());
                methodNode.visitMethodInsn(Opcodes.INVOKEINTERFACE, "java/util/Map", "get", "(Ljava/lang/Object;)Ljava/lang/Object;", true);

                String castClass = switch (Type.getReturnType(method).getDescriptor()) {
                    case "Z" -> "java/lang/Boolean";
                    case "B" -> "java/lang/Byte";
                    case "C" -> "java/lang/Character";
                    case "I" -> "java/lang/Integer";
                    case "S" -> "java/lang/Short";
                    case "J" -> "java/lang/Long";
                    case "F" -> "java/lang/Float";
                    case "D" -> "java/lang/Double";
                    default -> Type.getReturnType(method).getInternalName();
                };

                methodNode.visitTypeInsn(Opcodes.CHECKCAST, castClass);

                int returnOpcode = switch (method.getReturnType().getName()) {
                    case "boolean", "byte", "char", "int", "short" -> Opcodes.IRETURN;
                    case "long" -> Opcodes.LRETURN;
                    case "float" -> Opcodes.FRETURN;
                    case "double" -> Opcodes.DRETURN;
                    default -> Opcodes.ARETURN;
                };

                if (returnOpcode != Opcodes.ARETURN) {
                    methodNode.visitMethodInsn(Opcodes.INVOKEVIRTUAL, castClass,
                            switch (method.getReturnType().getName()) {
                                case "boolean" -> "booleanValue";
                                case "byte" -> "byteValue";
                                case "char" -> "charValue";
                                case "int" -> "intValue";
                                case "short" -> "shortValue";
                                case "long" -> "longValue";
                                case "float" -> "floatValue";
                                case "double" -> "doubleValue";
                                default ->
                                        throw new IllegalStateException("Unexpected value: " + method.getReturnType().getName());
                            }, "()" + Type.getDescriptor(method.getReturnType()), false
                    );
                }

                methodNode.visitInsn(returnOpcode);
                methodNode.visitEnd();
            }

            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
            klass.accept(writer);
            byte[] bytes = writer.toByteArray();
            customDifficultyClass = GrossFabricHacks.UNSAFE_LOADER.defineClass(klass.name, bytes);
        }
        try {
            return customDifficultyClass.asSubclass(Difficulty.class).getDeclaredConstructor(Map.class).newInstance(properties);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static HashMap<String, Object> generateBaseProperties(HashMap<String, Object> properties) {
        return generateBaseProperties(properties, Difficulties.STANDARD);
    }

    public static HashMap<String, Object> generateBaseProperties(HashMap<String, Object> properties, Difficulty difficulty) {
        Method[] methods = Difficulty.class.getDeclaredMethods();
        for (Method method : methods) {
            if (!Modifier.isPublic(method.getModifiers()) || method.getName().contains("getLocalizedName")) {
                continue;
            }
            try {
                properties.put(method.getName(), method.invoke(difficulty));
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException(e);
            }
        }
        return properties;
    }
}

package com.jcover;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.LookupSwitchInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TableSwitchInsnNode;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ClassAnalyzer {
    public CoverageData analyze(Class<?> clazz) throws IOException {
        ClassNode classNode = readClassNode(clazz);
        CoverageData data = new CoverageData(clazz.getName());
        addLinesAndBranches(classNode, data);
        return data;
    }

    public List<String> getMethodNames(Class<?> clazz) throws IOException {
        ClassNode classNode = readClassNode(clazz);
        List<String> names = new ArrayList<>();
        for (MethodNode method : classNode.methods) {
            names.add(method.name);
        }
        return names;
    }

    public static void addLinesAndBranches(ClassNode classNode, CoverageData data) {
        for (MethodNode method : classNode.methods) {
            int currentLine = -1;
            int branchCounter = 0;
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; instruction = instruction.getNext()) {
                if (instruction instanceof LineNumberNode lineNumber) {
                    currentLine = lineNumber.line;
                    data.addLine(currentLine);
                } else if (instruction instanceof JumpInsnNode jump && isConditionalJump(jump.getOpcode())) {
                    if (currentLine > 0) {
                        data.addBranch(branchKey(method, branchCounter, "taken"), currentLine);
                        data.addBranch(branchKey(method, branchCounter, "fallthrough"), currentLine);
                    }
                    branchCounter++;
                } else if (instruction instanceof TableSwitchInsnNode tableSwitch) {
                    if (currentLine > 0) {
                        for (int i = 0; i < tableSwitch.labels.size(); i++) {
                            data.addBranch(branchKey(method, branchCounter, "case" + i), currentLine);
                        }
                        data.addBranch(branchKey(method, branchCounter, "default"), currentLine);
                    }
                    branchCounter++;
                } else if (instruction instanceof LookupSwitchInsnNode lookupSwitch) {
                    if (currentLine > 0) {
                        for (int i = 0; i < lookupSwitch.labels.size(); i++) {
                            data.addBranch(branchKey(method, branchCounter, "case" + i), currentLine);
                        }
                        data.addBranch(branchKey(method, branchCounter, "default"), currentLine);
                    }
                    branchCounter++;
                }
            }
        }
    }

    public static String branchKey(MethodNode method, int branchCounter, String outcome) {
        return method.name + method.desc + ":" + branchCounter + ":" + outcome;
    }

    public static boolean isConditionalJump(int opcode) {
        return opcode == Opcodes.IFEQ
                || opcode == Opcodes.IFNE
                || opcode == Opcodes.IFLT
                || opcode == Opcodes.IFGE
                || opcode == Opcodes.IFGT
                || opcode == Opcodes.IFLE
                || opcode == Opcodes.IF_ICMPEQ
                || opcode == Opcodes.IF_ICMPNE
                || opcode == Opcodes.IF_ICMPLT
                || opcode == Opcodes.IF_ICMPGE
                || opcode == Opcodes.IF_ICMPGT
                || opcode == Opcodes.IF_ICMPLE
                || opcode == Opcodes.IF_ACMPEQ
                || opcode == Opcodes.IF_ACMPNE
                || opcode == Opcodes.IFNULL
                || opcode == Opcodes.IFNONNULL;
    }

    private ClassNode readClassNode(Class<?> clazz) throws IOException {
        String resource = "/" + clazz.getName().replace('.', '/') + ".class";
        try (InputStream input = openClassResource(clazz, resource)) {
            if (input == null) {
                throw new IOException("Could not read class bytes for " + clazz.getName());
            }
            ClassReader reader = new ClassReader(input);
            ClassNode classNode = new ClassNode();
            reader.accept(classNode, 0);
            return classNode;
        }
    }

    private InputStream openClassResource(Class<?> clazz, String resource) {
        InputStream input = clazz.getResourceAsStream(resource);
        if (input != null) {
            return input;
        }
        ClassLoader loader = clazz.getClassLoader();
        if (loader != null) {
            return loader.getResourceAsStream(resource.substring(1));
        }
        return ClassLoader.getSystemResourceAsStream(resource.substring(1));
    }
}

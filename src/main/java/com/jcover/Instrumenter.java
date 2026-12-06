package com.jcover;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.LookupSwitchInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TableSwitchInsnNode;

import java.util.ArrayList;
import java.util.List;

public class Instrumenter {
    private static final String RECORDER = "com/jcover/CoverageRecorder";

    public byte[] instrument(byte[] originalBytes) {
        ClassReader reader = new ClassReader(originalBytes);
        return instrument(originalBytes, reader.getClassName().replace('/', '.'));
    }

    public byte[] instrument(byte[] originalBytes, String className) {
        ClassReader reader = new ClassReader(originalBytes);
        ClassNode classNode = new ClassNode();
        reader.accept(classNode, 0);

        String binaryName = className == null || className.isBlank()
                ? classNode.name.replace('/', '.')
                : className;

        for (MethodNode method : classNode.methods) {
            instrumentMethod(method, binaryName);
        }

        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
        classNode.accept(writer);
        return writer.toByteArray();
    }

    private void instrumentMethod(MethodNode method, String binaryName) {
        List<Insertion> insertions = new ArrayList<>();
        int branchCounter = 0;

        for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; instruction = instruction.getNext()) {
            if (instruction instanceof LineNumberNode lineNumber) {
                insertions.add(new Insertion(instruction, recordLine(binaryName, lineNumber.line)));
            } else if (instruction instanceof JumpInsnNode jump && ClassAnalyzer.isConditionalJump(jump.getOpcode())) {
                insertions.add(new Insertion(jump.label, recordBranch(binaryName, ClassAnalyzer.branchKey(method, branchCounter, "taken"))));
                insertions.add(new Insertion(jump, recordBranch(binaryName, ClassAnalyzer.branchKey(method, branchCounter, "fallthrough"))));
                branchCounter++;
            } else if (instruction instanceof TableSwitchInsnNode tableSwitch) {
                for (int i = 0; i < tableSwitch.labels.size(); i++) {
                    insertions.add(new Insertion(tableSwitch.labels.get(i), recordBranch(binaryName, ClassAnalyzer.branchKey(method, branchCounter, "case" + i))));
                }
                insertions.add(new Insertion(tableSwitch.dflt, recordBranch(binaryName, ClassAnalyzer.branchKey(method, branchCounter, "default"))));
                branchCounter++;
            } else if (instruction instanceof LookupSwitchInsnNode lookupSwitch) {
                for (int i = 0; i < lookupSwitch.labels.size(); i++) {
                    insertions.add(new Insertion(lookupSwitch.labels.get(i), recordBranch(binaryName, ClassAnalyzer.branchKey(method, branchCounter, "case" + i))));
                }
                insertions.add(new Insertion(lookupSwitch.dflt, recordBranch(binaryName, ClassAnalyzer.branchKey(method, branchCounter, "default"))));
                branchCounter++;
            }
        }

        for (Insertion insertion : insertions) {
            method.instructions.insert(insertion.after(), insertion.instructions());
        }
    }

    private InsnList recordLine(String binaryName, int lineNumber) {
        InsnList instructions = new InsnList();
        instructions.add(new LdcInsnNode(binaryName));
        instructions.add(new LdcInsnNode(lineNumber));
        instructions.add(new MethodInsnNode(
                Opcodes.INVOKESTATIC,
                RECORDER,
                "record",
                "(Ljava/lang/String;I)V",
                false
        ));
        return instructions;
    }

    private InsnList recordBranch(String binaryName, String branchKey) {
        InsnList instructions = new InsnList();
        instructions.add(new LdcInsnNode(binaryName));
        instructions.add(new LdcInsnNode(branchKey));
        instructions.add(new MethodInsnNode(
                Opcodes.INVOKESTATIC,
                RECORDER,
                "recordBranch",
                "(Ljava/lang/String;Ljava/lang/String;)V",
                false
        ));
        return instructions;
    }

    private record Insertion(AbstractInsnNode after, InsnList instructions) {
    }
}

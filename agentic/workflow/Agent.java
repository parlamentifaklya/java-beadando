package agentic.workflow;

import java.io.*;
import java.util.*;
import agentic.workflow.llm.*;

public class Agent {
    private String name;
    private final List<WorkflowStep> steps = new ArrayList<>();

    public Agent(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException();
        }

        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null ||name.trim().isEmpty()) {
            throw new IllegalArgumentException();
        }

        this.name = name;
    }

    public void addStep(WorkflowStep step) {
        if (step == null) {
            throw new IllegalArgumentException();
        }

        for (WorkflowStep s : steps) {
            if (s.getName().equals(step.getName())) {
                throw new IllegalArgumentException();
            }
        }

        steps.add(step);
    }

    public int getStepCount() {
        return steps.size();
    }

    public WorkflowStep findStepByName(String stepName) {
        if (stepName == null ||stepName.trim().isEmpty()) {
            throw new IllegalArgumentException();
        }

        String target = stepName.trim();

        for (WorkflowStep s : steps) {
            if (s.getName().equals(target)) {
                return s;
            }
        }

        return null;
    }

    public List<WorkflowStep> getSteps() {
        return List.copyOf(steps);
    }

    public void run() {
        for (WorkflowStep s : steps) {
            IO.println(s.getName() + ": " + s.simulateResponse());
        }
    }

    private static WorkflowStep parseStep(BufferedReader reader) throws IOException, WorkflowFormatException {
        Map<String, String> map = new HashMap<>();
        String line;

        while ((line = reader.readLine()) != null) {
            line = line.trim();

            if (line.equals("ENDSTEP")) {
                break;
            }

            if (!line.contains("=")) {
                throw new WorkflowFormatException("Invalid line");
            }

            String[] parts = line.split("=", 2);
            String key = parts[0].trim();
            String value = parts[1].trim();
    
            if (!List.of("name", "prompt", "systemPrompt", "output").contains(key)) {
                throw new WorkflowFormatException("Unknown field");
            }
    
            if (map.containsKey(key)) {
                throw new WorkflowFormatException("Duplicate field");
            }

            map.put(key, value);
        }

        if (!map.keySet().containsAll(List.of("name", "prompt", "systemPrompt", "output"))) {
            throw new WorkflowFormatException("Missing field");
        }

        SchemaType type;
        try {
            type = SchemaType.valueOf(map.get("output"));
        } catch (Exception e) {
            throw new WorkflowFormatException("Invalid enum", e);
        }
        
        return new WorkflowStep(map.get("name"), map.get("prompt"), map.get("systemPrompt"), new StructuredOutput(type));
    }

    public static Agent loadAgent(String filename) throws IOException, WorkflowFormatException {
        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException();
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;

            while ((line = reader.readLine()) != null && line.trim().isEmpty());

            if (line == null || !line.startsWith("AGENT:")) {
                throw new WorkflowFormatException("Missing AGENT");
            }

            String name = line.substring(6).trim();
            Agent agent = new Agent(name);

            Set<String> names = new HashSet<>();

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.equals("STEP")) {
                    WorkflowStep step = parseStep(reader);

                    if (!names.add(step.getName())) {
                        throw new WorkflowFormatException("Duplicate step");
                    }

                    agent.addStep(step);
                }
            }

            return agent;
        }
    }
}

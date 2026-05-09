package agentic.workflow;

import agentic.workflow.llm.*;

public class WorkflowStep {
    private String name;
    private String prompt;
    private String systemPrompt;
    private StructuredOutput structuredOutput;

    public WorkflowStep(String name, String prompt, String systemPrompt, StructuredOutput so) {
        if (isBlank(name) || isBlank(prompt) || isBlank(systemPrompt) || so == null) {
            throw new IllegalArgumentException();
        }

        this.name = name;
        this.prompt = prompt;
        this.systemPrompt = systemPrompt;
        this.structuredOutput = so;
    }

    public boolean expectsStructuredOutput() {
        return structuredOutput != null && structuredOutput.size() > 0;
    }

    public String simulateResponse() {
        SchemaType type = structuredOutput.getSchemaTypes()[0];

        return switch (type) {
            case INT -> "0";
            case STRING -> "sample";
            case BOOLEAN -> "true";
            case LIST_INT -> "[1,2,3]";
            case LIST_STRING -> "[\"a\",\"b\"]";
            case MAP_STRING_STRING -> "{\"kulcs\":\"érték\"}";
        };
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPrompt() {
        return prompt; 
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public void setSystemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }

    public StructuredOutput getStructuredOutput() {
        return structuredOutput;
    }

    public void setStructuredOutput(StructuredOutput structuredOutput) {
        this.structuredOutput = structuredOutput;
    }
}

package agentic.workflow;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.PrintWriter;

public class AgentTest {

    @Test
    void testStepCount() {
        Agent agent = new Agent("test");

        WorkflowStep step = new WorkflowStep(
                "step1",
                "prompt",
                "system",
                new agentic.workflow.llm.StructuredOutput(
                        agentic.workflow.llm.SchemaType.INT
                )
        );

        agent.addStep(step);

        assertEquals(1, agent.getStepCount());
    }

    @Test
    void testAddDuplicateStepRejected() {
        Agent agent = new Agent("test");

        WorkflowStep step1 = new WorkflowStep("step1", "p", "s",
                new agentic.workflow.llm.StructuredOutput(
                        agentic.workflow.llm.SchemaType.INT));

        WorkflowStep step2 = new WorkflowStep("step1", "p", "s",
                new agentic.workflow.llm.StructuredOutput(
                        agentic.workflow.llm.SchemaType.INT));

        agent.addStep(step1);

        assertThrows(IllegalArgumentException.class, () -> {
            agent.addStep(step2);
        });
    }

    @Test
    void findStepByName() {
        Agent agent = new Agent("test");

        WorkflowStep step = new WorkflowStep("abc", "p", "s",
                new agentic.workflow.llm.StructuredOutput(
                        agentic.workflow.llm.SchemaType.INT));

        agent.addStep(step);

        assertNotNull(agent.findStepByName("abc"));
    }

    @Test
    void findStepByNameMissing() {
        Agent agent = new Agent("test");

        assertNull(agent.findStepByName("nope"));
    }

    @Test
    void testLoadAgentSuccess() throws Exception {
        File f = File.createTempFile("agent", ".txt");

        try (PrintWriter pw = new PrintWriter(f)) {
            pw.println("AGENT: TestAgent");
            pw.println("STEP");
            pw.println("name=step1");
            pw.println("prompt=p");
            pw.println("systemPrompt=s");
            pw.println("output=INT");
            pw.println("ENDSTEP");
        }

        Agent agent = Agent.loadAgent(f.getAbsolutePath());

        assertEquals(1, agent.getStepCount());
    }

    @Test
    void testLoadAgentRejectsMissingHeader() {
        File f = new File("bad.txt");

        assertThrows(Exception.class, () -> {
            Agent.loadAgent(f.getAbsolutePath());
        });
    }

    @Test
    void testLoadAgentRejectsDuplicateStepNames() throws Exception {
        File f = File.createTempFile("agent", ".txt");

        try (PrintWriter pw = new PrintWriter(f)) {
            pw.println("AGENT: Test");
            pw.println("STEP");
            pw.println("name=step1");
            pw.println("prompt=p");
            pw.println("systemPrompt=s");
            pw.println("output=INT");
            pw.println("ENDSTEP");

            pw.println("STEP");
            pw.println("name=step1");
            pw.println("prompt=p");
            pw.println("systemPrompt=s");
            pw.println("output=INT");
            pw.println("ENDSTEP");
        }

        assertThrows(Exception.class, () -> {
            Agent.loadAgent(f.getAbsolutePath());
        });
    }
}
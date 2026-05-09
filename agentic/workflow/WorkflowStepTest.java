package agentic.workflow;

import agentic.workflow.llm.SchemaType;
import agentic.workflow.llm.StructuredOutput;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WorkflowStepTest {

    @Test
    void testExpectsStructuredOutput() {
        StructuredOutput so = new StructuredOutput(SchemaType.INT);

        WorkflowStep step = new WorkflowStep(
                "step1",
                "prompt text",
                "system text",
                so
        );

        assertTrue(step.expectsStructuredOutput());
    }
}
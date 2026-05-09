package agentic.workflow.llm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class StructuredOutputTest {

    @Test
    void testSize() {
        StructuredOutput so = new StructuredOutput(
                SchemaType.INT,
                SchemaType.STRING
        );

        assertEquals(2, so.size());
    }

    @Test
    void testContainsExistingType() {
        StructuredOutput so = new StructuredOutput(
                SchemaType.INT,
                SchemaType.BOOLEAN
        );

        assertTrue(so.contains(SchemaType.INT));
    }

    @Test
    void testContainsMissingType() {
        StructuredOutput so = new StructuredOutput(
                SchemaType.STRING,
                SchemaType.BOOLEAN
        );

        assertFalse(so.contains(SchemaType.INT));
    }
}
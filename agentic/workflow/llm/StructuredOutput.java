package agentic.workflow.llm;

public class StructuredOutput {
    private final SchemaType[] schemaTypes;

    public StructuredOutput(SchemaType... schemaTypes) {
        if (schemaTypes == null ||schemaTypes.length == 0) {
            throw new IllegalArgumentException();
        }

        for (SchemaType t : schemaTypes) {
            if (t == null) {
                throw new NullPointerException();
            }
        }

        this.schemaTypes = schemaTypes.clone();
    }

    public SchemaType[] getSchemaTypes() {
        return schemaTypes.clone();
    }

    public boolean contains(SchemaType type) {
        for (SchemaType t : schemaTypes) {
            if (t == type) {
                return true;
            }
        }

        return false;
    }

    public int size() {
        return schemaTypes.length;
    }
}

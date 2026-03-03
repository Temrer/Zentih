package com.Temrer.MyTrello.Automation;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

public class LuaPrinter {

    public static String print(LuaValue value) {
        return formatNode(value, 0);
    }

    private static String formatNode(LuaValue value, int indent) {
        // 1. Base Case: Handle Primitives (Strings, Numbers, Booleans, Nil)
        if (!value.istable()) {
            if (value.isstring()) {
                return "\"" + value.tojstring() + "\""; // Wrap strings in quotes
            }
            return value.tojstring();
        }

        LuaTable table = value.checktable();

        // 2. Base Case: Empty Table
        if (table.next(LuaValue.NIL).arg1().isnil()) {
            return "{}";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{");

        // 3. Multiline Check: If the table contains nested tables, format with line breaks
        boolean isMultiline = false;
        LuaValue kCheck = LuaValue.NIL;
        while (true) {
            Varargs n = table.next(kCheck);
            if ((kCheck = n.arg1()).isnil()) break;

            if (n.arg(2).istable()) {
                isMultiline = true;
                break;
            }
        }

        String indentStr = "  ".repeat(indent);
        String childIndentStr = "  ".repeat(indent + 1);

        if (isMultiline) sb.append("\n");

        // 4. Iterate through the table using Luaj's native next() function
        LuaValue k = LuaValue.NIL;
        boolean first = true;

        while (true) {
            Varargs n = table.next(k);
            if ((k = n.arg1()).isnil()) break; // No more keys
            LuaValue v = n.arg(2);             // The value

            // Comma separation
            if (!first) {
                sb.append(",");
                sb.append(isMultiline ? "\n" : " ");
            } else {
                first = false;
            }

            if (isMultiline) sb.append(childIndentStr);

            // 5. Format the Key
            if (k.isint()) {
                sb.append("[").append(k.toint()).append("]");
            } else if (k.isstring()) {
                sb.append("\"").append(k.tojstring()).append("\"");
            } else {
                sb.append("[").append(k.tojstring()).append("]"); // Fallback
            }

            // The separator you requested
            sb.append(":");

            // 6. Format the Value (Recursive Call)
            sb.append(formatNode(v, indent + 1));
        }

        if (isMultiline) {
            sb.append("\n").append(indentStr);
        }
        sb.append("}");

        return sb.toString();
    }
}
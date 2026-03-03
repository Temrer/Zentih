package com.Temrer.MyTrello.Automation;

import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class CustomLuaPrint extends VarArgFunction {

    @Override
    public Varargs invoke(Varargs args) {
        StringBuilder sb = new StringBuilder();

        // narg() tells us exactly how many arguments were passed to print(...)
        int numArgs = args.narg();

        // Loop through all arguments (Lua is 1-indexed!)
        for (int i = 1; i <= numArgs; i++) {
            LuaValue currentArg = args.arg(i);

            // 1. If it's a table, use our fancy Roblox-style printer
            if (currentArg.istable()) {
                sb.append(LuaPrinter.print(currentArg));
            }
            // 2. If it's nil, explicitly print "nil"
            else if (currentArg.isnil()) {
                sb.append("nil");
            }
            // 3. If it's a string, wrap it in quotes'
            else if (currentArg.type() == LuaValue.TSTRING) {
                sb.append("\"").append(currentArg.tojstring()).append("\"");
            }
            // 4. Otherwise, just convert it to a normal string
            else {
                sb.append(currentArg.tojstring());
            }

            // Replicate standard Lua behavior: separate multiple args with a tab or space
            if (i < numArgs) {
                sb.append("\t");
            }
        }

        System.out.println(sb);

        // Print functions in Lua don't return anything, so return NIL
        return LuaValue.NIL;
    }
}

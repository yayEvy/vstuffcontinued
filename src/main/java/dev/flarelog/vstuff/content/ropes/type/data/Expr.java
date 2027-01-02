package dev.flarelog.vstuff.content.ropes.type.data;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public class Expr<T extends Number> {
    private final String expr;
    private final T value;

    private Expr(String expr, T value) {
        this.expr = expr;
        this.value = value;
    }

    public static <T extends Number> Expr<T> of(T value) {
        return new Expr<>(null, value);
    }

    public static <T extends Number> Expr<T> of(String expr) {
        return new Expr<>(expr,  null);
    }

    public static String expr(String jexl) {
        if (ExpressionParser.isExpression(jexl)) {
            return jexl;
        } else {
            return "${" + jexl + "}";
        }
    }

    @JsonValue
    public Object toJson() {
        return expr != null ? expr(expr) : value;
    }
}

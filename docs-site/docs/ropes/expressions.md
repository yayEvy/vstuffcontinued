---
sidebar_position: 2
---

# Expressions

Any string value in a [rope type](rope-types.md) joint that is written as `${...}` is an expression. It is calculated each time a joint is built, and the result replaces the string, so it can use values that depend on the rope.

```json
"maxDistance": "${maxDistance}",
"damping": "${1e5 * segments}"
```

The whole value has to be the expression. `"${maxDistance} * 2"` is not an expression. Write `"${maxDistance * 2}"`.

A string without `${...}` is left alone.

## Variables

| Variable | Value |
|---|---|
| `maxDistance` | The distance limit for one segment: the gap between bodies times `1 + sag`. |
| `segments` | The number of segments in the rope. |
| `sag` | The sag factor from the mod. It was 0.08 when this page was written. |

The numbers change with the rope, and they follow it when a pulley changes its length.

## Writing expressions

Expressions use [Apache Commons JEXL](https://commons.apache.org/proper/commons-jexl/). Some things to know:

- `^` is bitwise XOR, not a power. Use `1e9` for a big number, or `math:pow(10, 9)`.
- `math:` gives access to the Java `Math` functions, for example `math:sqrt(segments)`.
- `segments` is a whole number, so a division like `1 / segments` may be done on integers. Use `1.0 / segments` to be safe.
- The result has to be a number, or a boolean for a boolean field.
- An unknown name, such as a typo in a variable, is an error and not a zero.

## Checked when the datapack loads

Every expression is run once with sample values when the rope type loads. A syntax error or an unknown variable stops that rope type from loading, with a message in the log. Errors that depend on a real rope, such as a division by zero, can't be caught that way.

Expressions run in a restricted mode, so they can't call arbitrary Java code.
---
sidebar_position: 1
---

# Rope types

A rope type is a datapack JSON file that describes how a rope is built: which physics body each rope segment uses and which joints connect them.

## Where the file goes

```
data/<namespace>/vstuff/rope/type/<name>.json
```

The mod ships `vstuff:normal` at `data/vstuff/vstuff/rope/type/normal.json`.

## Structure

```json
{
  "bodyData": { ... },
  "endJoints": [ { ... } ],
  "connectingJoints": [ { ... } ],
  "selfCollision": false
}
```

| Field | Meaning |
|---|---|
| `bodyData` | The physics body used for the points along the rope. |
| `endJoints` | Joints for the **first and last** segment of the rope. A segment links two bodies, or a body and an attachment point. |
| `connectingJoints` | Joints for every **other** segment. |
| `selfCollision` | `true`: the bodies of one rope collide with each other. `false`: they don't. |

Both joint fields are lists, so a segment can have more than one joint. The same joints are built for every segment of that kind. A rope with a single segment is both a first and a last segment, so it uses `endJoints`.

## Body data

```json
"bodyData": {
  "mass": 50.0,
  "shape": { "type": "sphere", "radius": 0.125 },
  "staticFriction": 0.5,
  "dynamicFriction": 0.5,
  "restitution": 0.0
}
```

| Field | Required | Notes |
|---|---|---|
| `mass` | yes | Mass of each body. |
| `shape` | yes | Passed to Valkyrien Skies as a body shape. `sphere` with a `radius` is the one the mod uses. |
| `staticFriction`, `dynamicFriction`, `restitution` | no | Default to the Valkyrien Skies defaults when left out. |

## Joints

Each entry in `endJoints` and `connectingJoints` is a joint object. `type` picks the kind of joint. The mod uses `distance`:

```json
{
  "type": "distance",
  "maxDistance": "${maxDistance}",
  "minDistance": 0,
  "compliance": 10000,
  "stiffness": 10000000,
  "damping": 100000,
  "tolerance": 1000,
  "maxForceTorque": { "maxForce": 10, "maxTorque": 10 }
}
```

The values are handed to the Valkyrien Skies distance joint. Check its documentation for exactly what each one does.

Don't write `shipId0`, `shipId1`, `pose0` or `pose1`. The mod fills those in for every joint it builds, and overwrites anything you put there.

Any string value in a joint can be an [expression](expressions.md) such as `"${maxDistance}"`. That is how a rope type uses values that depend on the rope.

## Full example

```json title="data/vstuff/vstuff/rope/type/normal.json"
{
  "bodyData": {
    "mass": 50.0,
    "shape": { "type": "sphere", "radius": 0.125 }
  },
  "connectingJoints": [
    {
      "type": "distance",
      "compliance": 10000,
      "damping": 100000,
      "maxDistance": "${maxDistance}",
      "maxForceTorque": { "maxForce": 10, "maxTorque": 10 },
      "minDistance": 0,
      "stiffness": 10000000,
      "tolerance": 1000
    }
  ],
  "endJoints": [
    {
      "type": "distance",
      "compliance": 10000,
      "damping": 100000,
      "maxDistance": "${maxDistance}",
      "maxForceTorque": { "maxForce": 10, "maxTorque": 10 },
      "minDistance": 0,
      "stiffness": 10000000,
      "tolerance": 1000
    }
  ],
  "selfCollision": false
}
```

## If the file doesn't load

A rope type is checked when the datapack loads. A missing required field, a malformed `${...}` expression, or an unknown variable in an expression makes the entry fail, and the error appears in the game log.
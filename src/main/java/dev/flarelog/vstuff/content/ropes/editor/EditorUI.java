package dev.flarelog.vstuff.content.ropes.editor;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.flarelog.vstuff.content.ropes.type.RopeType;
import dev.flarelog.vstuff.network.VStuffPackets;
import dev.flarelog.vstuff.network.packets.rope.EditorTypeSetPacket;
import dev.jcm.arbor.Arbor;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.interactable.Button;
import dev.jcm.arbor.components.layout.Center;
import dev.jcm.arbor.components.layout.Column;
import dev.jcm.arbor.components.utils.Container;
import dev.jcm.arbor.components.utils.Padding;
import dev.jcm.arbor.components.utils.Sized;
import dev.jcm.arbor.components.utils.Text;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.Pad;
import dev.jcm.arbor.utils.Size;
import net.minecraft.nbt.NbtOps;

public class EditorUI implements UIComponent {

    private String json =
            """
                    {
                      "bodyData": {
                        "mass": 50.0,
                        "shape": {
                          "type": "sphere",
                          "radius": 0.125
                        }
                      },
                      "connectingJoints": [
                        {
                          "type": "distance",
                          "compliance": 10000,
                          "damping": 100000,
                          "maxDistance": "${maxDistance}",
                          "maxForceTorque": {
                            "maxForce": 10,
                            "maxTorque": 10
                          },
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
                          "maxForceTorque": {
                            "maxForce": 10,
                            "maxTorque": 10
                          },
                          "minDistance": 0,
                          "stiffness": 10000000,
                          "tolerance": 1000
                        }
                      ],
                      "selfCollision": false
                    }
                    """;

    @Override
    public UIComponent build(Layout layout, Theme theme) {
        return new Center(
                new Column.Builder().withSpacing(8).build(
                        new Text.Builder("Edit JSON Configuration"),
                        new Sized(Size.staticSize(320, 220), // Width and height of the editing area
                                new Container.Builder().withChild(
                                        new Padding(
                                                new Pad.Builder().all(6).build(),
                                                new MultilineTextField(json, updatedJson -> {
                                                    this.json = updatedJson;
                                                    // Handle live updates or saving here
                                                    Arbor.LOGGER.info("Config updated:\n{}", updatedJson);
                                                })
                                        )
                                )
                        ),
                        new Button.Builder().withOnPress((i) -> {
                            VStuffPackets.channel().sendToServer(new EditorTypeSetPacket(RopeType.CODEC.decode(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow(false, (sting) -> {}).getFirst()));
                                }
                        ).build(new Text.Builder("meow"))
                )
        );
    }
}

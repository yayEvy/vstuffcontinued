package dev.flarelog.vstuff.content.ropes;

import lombok.Getter;
import lombok.Setter;

@Getter
public final class RopeEnd {
    final int index;
    volatile float feed;
    @Setter
    volatile boolean dirty;

    RopeEnd(int index, float feed) {
        this.index = index;
        this.feed = feed;
    }

    void setFeed(float value) {
        feed = value;
        dirty = true;
    }

    /**
     * Index of this end's segment in a list of count segments
     */
    int segmentIndex(int count) {
        return index == 0 ? 0 : count - 1;
    }
}
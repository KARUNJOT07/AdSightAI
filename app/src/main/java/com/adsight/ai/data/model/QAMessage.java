package com.adsight.ai.data.model;

/** Simple immutable model for a chat message in the Q&A screen. */
public class QAMessage {
    public final String  text;
    public final boolean isUser; // true = user bubble, false = AI bubble

    public QAMessage(String text, boolean isUser) {
        this.text   = text;
        this.isUser = isUser;
    }
}

package com.lost.shared.network;

public class NetworkProtocol {
    public static final int PORT = 5555;

    // Message Types
    public static final String LOGIN = "LOGIN";
    public static final String MOVE = "MOVE";
    public static final String MAP_DATA = "MAP";
    public static final String NEW_PLAYER = "NEW_PLAYER";
    public static final String PLAYER_LEFT = "PLAYER_LEFT";
    public static final String UPDATE_POS = "UPDATE_POS"; // UPDATE_POS:ID:X:Y
}
